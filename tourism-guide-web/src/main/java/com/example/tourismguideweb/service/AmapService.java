package com.example.tourismguideweb.service;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.example.tourismguideweb.entity.Destination;
import com.example.tourismguideweb.mapper.DestinationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
public class AmapService {

    @Value("${amap.api.key}")
    private String apiKey;

    @Value("${amap.api.base-url}")
    private String baseUrl;

    @Autowired(required = false)
    private DestinationMapper destinationMapper;

    /** POI缓存：避免重复调用消耗API免费额度，TTL 24小时 */
    private static final long POI_CACHE_TTL = 24 * 60 * 60 * 1000L;
    private static final int POI_CACHE_MAX = 100;
    private static final Map<String, Map<String, Object>> poiCache = new java.util.LinkedHashMap<>() {
        protected boolean removeEldestEntry(Map.Entry eldest) {
            return size() > POI_CACHE_MAX;
        }
    };

    private Map<String, Object> getCached(String key) {
        Map<String, Object> entry = poiCache.get(key);
        if (entry == null) return null;
        long ts = (long) entry.get("_cacheTime");
        if (System.currentTimeMillis() - ts > POI_CACHE_TTL) {
            poiCache.remove(key);
            return null;
        }
        log.info("命中POI缓存: {}", key);
        return entry;
    }

    private void putCache(String key, Map<String, Object> data) {
        if (data == null) return;
        data.put("_cacheTime", System.currentTimeMillis());
        synchronized (poiCache) {
            poiCache.put(key, data);
        }
    }

    /** 搜索 POI 列表 */
    public List<Map<String, Object>> searchPoi(String keyword, String city, Integer page, Integer size) {
        String url = baseUrl + "/v3/place/text?key=" + apiKey
                + "&keywords=" + encode(keyword)
                + "&city=" + encode(city != null ? city : "")
                + "&offset=" + (size != null ? size : 10)
                + "&page=" + (page != null ? page : 1)
                + "&extensions=all";
        try {
            String body = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(body);
            if (!"1".equals(json.getStr("status"))) {
                log.warn("高德POI搜索失败: {}", json.getStr("info"));
                return List.of();
            }
            JSONArray pois = json.getJSONArray("pois");
            List<Map<String, Object>> result = new ArrayList<>();
            for (int i = 0; i < pois.size(); i++) {
                JSONObject poi = pois.getJSONObject(i);
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("id", poi.getStr("id"));
                item.put("name", poi.getStr("name"));
                item.put("address", poi.getStr("address"));
                item.put("city", poi.getStr("cityname"));
                item.put("province", poi.getStr("pname"));
                String[] loc = poi.getStr("location").split(",");
                item.put("longitude", loc.length > 0 ? new BigDecimal(loc[0]) : null);
                item.put("latitude", loc.length > 1 ? new BigDecimal(loc[1]) : null);
                item.put("category", poi.getStr("type"));
                item.put("tel", poi.getStr("tel"));
                item.put("photos", poi.get("photos"));
                // 深度信息
                if (poi.containsKey("biz_ext")) {
                    JSONObject biz = poi.getJSONObject("biz_ext");
                    item.put("openTime", biz.getStr("opentime", ""));
                    item.put("rating", biz.getStr("rating", ""));
                    item.put("cost", biz.getStr("cost", ""));
                }
                result.add(item);
            }
            return result;
        } catch (Exception e) {
            log.error("高德POI搜索异常: {}", e.getMessage());
            return List.of();
        }
    }

    /** 获取 POI 详情 */
    public Map<String, Object> getPoiDetail(String poiId) {
        String url = baseUrl + "/v3/place/detail?key=" + apiKey + "&id=" + encode(poiId);
        try {
            String body = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(body);
            if (!"1".equals(json.getStr("status")) || json.getJSONArray("pois").isEmpty()) {
                return Map.of();
            }
            JSONObject poi = json.getJSONArray("pois").getJSONObject(0);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("name", poi.getStr("name"));
            result.put("address", poi.getStr("address"));
            result.put("city", poi.getStr("cityname"));
            result.put("province", poi.getStr("pname"));
            String[] loc = poi.getStr("location").split(",");
            result.put("longitude", loc.length > 0 ? new BigDecimal(loc[0]) : null);
            result.put("latitude", loc.length > 1 ? new BigDecimal(loc[1]) : null);

            // 深度信息
            JSONObject deep = poi.getJSONObject("deep_info");
            if (deep != null) {
                result.put("description", deep.getStr("intro", ""));
                result.put("openTime", deep.getStr("open_time", ""));
                result.put("ticketInfo", deep.getStr("ticket", ""));
                result.put("tips", deep.getStr("tips", ""));
            }

            // 图片
            JSONArray photos = poi.getJSONArray("photos");
            if (photos != null && !photos.isEmpty()) {
                JSONObject first = photos.getJSONObject(0);
                result.put("imageUrl", first.getStr("url", ""));
            }

            return result;
        } catch (Exception e) {
            log.error("高德POI详情异常: {}", e.getMessage());
            return Map.of();
        }
    }

    /** 获取周边美食/住宿 */
    public List<Map<String, Object>> searchNearby(String location, String types, Integer radius) {
        String url = baseUrl + "/v5/place/around?key=" + apiKey
                + "&location=" + encode(location)
                + "&types=" + encode(types)
                + "&radius=" + (radius != null ? radius : 2000);
        try {
            String body = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(body);
            if (!"1".equals(json.getStr("status"))) return List.of();
            JSONArray pois = json.getJSONArray("pois");
            List<Map<String, Object>> result = new ArrayList<>();
            int limit = Math.min(pois.size(), 6);
            for (int i = 0; i < limit; i++) {
                JSONObject p = pois.getJSONObject(i);
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", p.getStr("name"));
                item.put("address", p.getStr("address"));
                String[] loc = p.getStr("location").split(",");
                item.put("longitude", loc.length > 0 ? new BigDecimal(loc[0]) : null);
                item.put("latitude", loc.length > 1 ? new BigDecimal(loc[1]) : null);
                item.put("cost", p.getStr("business_area", ""));
                JSONArray photos = p.getJSONArray("photos");
                if (photos != null && !photos.isEmpty()) {
                    item.put("imageUrl", photos.getJSONObject(0).getStr("url", ""));
                }
                result.add(item);
            }
            return result;
        } catch (Exception e) {
            log.error("高德周边搜索异常: {}", e.getMessage());
            return List.of();
        }
    }

    /** 带缓存的周边检索入口 */
    public Map<String, Object> getNearbyPois(Long destinationId, BigDecimal longitude, BigDecimal latitude, String province) {
        String cacheKey = "poi_" + destinationId;
        Map<String, Object> cached = getCached(cacheKey);
        if (cached != null) {
            Map<String, Object> copy = new LinkedHashMap<>(cached);
            copy.remove("_cacheTime");
            return copy;
        }
        Map<String, Object> result;
        if ("中国".equals(province)) {
            result = searchNearbyPois(longitude, latitude);
        } else {
            result = searchNearbyPoisOsm(longitude, latitude);
        }
        if (result != null) putCache(cacheKey, result);
        return result;
    }

    /** 获取周边酒店、餐饮、交通场站（按评分排序，每类最多5个） */
    public Map<String, Object> searchNearbyPois(BigDecimal longitude, BigDecimal latitude) {
        String location = longitude.toPlainString() + "," + latitude.toPlainString();
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("restaurants", searchNearbyByType(location, "050000", 3000));
        result.put("hotels", searchNearbyByType(location, "100000", 5000));
        result.put("transits", searchNearbyByType(location, "150000", 5000));

        return result;
    }

    /** 按类型搜索周边，提取名称/地址/距离/评分 */
    private List<Map<String, Object>> searchNearbyByType(String location, String types, int radius) {
        String url = baseUrl + "/v5/place/around?key=" + apiKey
                + "&location=" + encode(location)
                + "&types=" + encode(types)
                + "&radius=" + radius
                + "&offset=10&page=1&extensions=all";
        try {
            String body = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(body);
            if (!"1".equals(json.getStr("status"))) return List.of();
            JSONArray pois = json.getJSONArray("pois");
            List<Map<String, Object>> items = new ArrayList<>();
            for (int i = 0; i < pois.size(); i++) {
                JSONObject p = pois.getJSONObject(i);
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", p.getStr("name"));
                item.put("address", p.getStr("address"));
                item.put("distance", p.getStr("distance")); // 高德返回的直线距离，单位米
                // 评分（biz_ext.rating 或 deep_info.rating）
                String rating = "";
                JSONObject biz = p.getJSONObject("biz_ext");
                if (biz != null) rating = biz.getStr("rating", "");
                if (rating.isEmpty()) {
                    JSONObject deep = p.getJSONObject("deep_info");
                    if (deep != null) rating = deep.getStr("rating", "");
                }
                item.put("rating", rating);
                // 分类
                item.put("type", p.getStr("type"));
                // 图片
                JSONArray photos = p.getJSONArray("photos");
                if (photos != null && !photos.isEmpty()) {
                    item.put("imageUrl", fixPhotoUrl(photos.getJSONObject(0).getStr("url", "")));
                }
                // 电话
                item.put("tel", p.getStr("tel"));
                items.add(item);
            }
            // 按评分降序排列
            items.sort((a, b) -> {
                double ra = parseRating((String) a.getOrDefault("rating", "0"));
                double rb = parseRating((String) b.getOrDefault("rating", "0"));
                return Double.compare(rb, ra);
            });
            // 每类取前5个
            return items.size() > 5 ? items.subList(0, 5) : items;
        } catch (Exception e) {
            log.error("周边检索异常: {}", e.getMessage());
            return List.of();
        }
    }

    private double parseRating(String s) {
        try { return Double.parseDouble(s); } catch (Exception e) { return 0; }
    }

    /** 境外周边检索（OpenStreetMap Overpass API，免费免密钥） */
    public Map<String, Object> searchNearbyPoisOsm(BigDecimal longitude, BigDecimal latitude) {
        double lat = latitude.doubleValue();
        double lng = longitude.doubleValue();
        String[] overpassUrls = {
            "https://overpass-api.de/api/interpreter",
            "https://overpass.kumi.systems/api/interpreter"
        };

        // Overpass QL 查询：酒店、餐饮、交通场站
        String query = "[out:json];("
                + "node[\"tourism\"=\"hotel\"](around:5000," + lat + "," + lng + ");"
                + "node[\"amenity\"~\"restaurant|cafe|fast_food\"](around:3000," + lat + "," + lng + ");"
                + "node[\"public_transport\"=\"station\"](around:5000," + lat + "," + lng + ");"
                + "node[\"railway\"=\"station\"](around:5000," + lat + "," + lng + ");"
                + "node[\"amenity\"=\"bus_station\"](around:5000," + lat + "," + lng + ");"
                + "node[\"aeroway\"~\"aerodrome|terminal\"](around:10000," + lat + "," + lng + ");"
                + ");out body 15;";

        String body = null;
        for (String url : overpassUrls) {
            try {
                cn.hutool.http.HttpRequest req = cn.hutool.http.HttpRequest.post(url)
                        .header("User-Agent", "TourismGuide/1.0")
                        .header("Accept", "application/json")
                        .timeout(30000);
                req.form("data", query);
                body = req.execute().body();
                if (body != null && !body.isEmpty() && body.trim().startsWith("{")) break;
                log.warn("OSM节点 {} 返回非JSON: {}", url, body != null ? body.substring(0, Math.min(200, body.length())) : "null");
                body = null;
            } catch (Exception e) {
                log.warn("OSM节点 {} 不可用: {}", url, e.getMessage());
            }
        }
        if (body == null || body.isEmpty()) {
            log.warn("所有OSM节点均不可用");
            return null;
        }
        log.info("OSM返回长度: {}", body.length());
        try {
            JSONObject json = JSONUtil.parseObj(body);
            JSONArray elements = json.getJSONArray("elements");
            if (elements == null || elements.isEmpty()) return null;

            List<Map<String, Object>> hotels = new ArrayList<>();
            List<Map<String, Object>> restaurants = new ArrayList<>();
            List<Map<String, Object>> transits = new ArrayList<>();

            for (int i = 0; i < elements.size(); i++) {
                JSONObject el = elements.getJSONObject(i);
                String type = el.getStr("type");
                if (!"node".equals(type)) continue;

                double elLat = el.getDouble("lat"), elLng = el.getDouble("lon");
                int distM = (int) haversineM(lat, lng, elLat, elLng);

                JSONObject tags = el.getJSONObject("tags");
                if (tags == null) continue;
                String name = tags.getStr("name");
                if (name == null || name.isEmpty()) continue;

                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", name);
                item.put("distance", String.valueOf(distM));
                item.put("address", tags.getStr("addr:street", tags.getStr("addr:full", "")));
                item.put("rating", tags.getStr("stars", "")); // OSM 偶有 star 标签

                String tourism = tags.getStr("tourism", "");
                String amenity = tags.getStr("amenity", "");
                String railway = tags.getStr("railway", "");
                String aeroway = tags.getStr("aeroway", "");
                String pubTrans = tags.getStr("public_transport", "");

                if ("hotel".equals(tourism)) {
                    hotels.add(item);
                } else if ("restaurant".equals(amenity) || "cafe".equals(amenity) || "fast_food".equals(amenity)) {
                    restaurants.add(item);
                } else {
                    transits.add(item);
                }
            }

            // 过滤低评分（有评分且<3的去除，无评分保留）
            restaurants = filterLowRating(restaurants);
            hotels = filterLowRating(hotels);
            transits = filterLowRating(transits);

            // 每类去重去空
            List<Map<String, Object>> rList = limitDistinct(restaurants, 5);
            List<Map<String, Object>> hList = limitDistinct(hotels, 5);
            List<Map<String, Object>> tList = limitDistinct(transits, 5);
            if (rList.isEmpty() && hList.isEmpty() && tList.isEmpty()) return null;
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("restaurants", rList);
            result.put("hotels", hList);
            result.put("transits", tList);
            return result;
        } catch (Exception e) {
            log.error("OSM周边检索异常: {}", e.getMessage());
            return null;
        }
    }

    /** Haversine 距离(米) */
    private double haversineM(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 6371000.0 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /** 过滤低评分：有评分且<3的去除，无评分保留 */
    private List<Map<String, Object>> filterLowRating(List<Map<String, Object>> list) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> item : list) {
            double r = parseRating((String) item.getOrDefault("rating", ""));
            if (r == 0 || r >= 3.0) result.add(item);
        }
        return result;
    }

    /** 按名称去重 + 限制条数 */
    private List<Map<String, Object>> limitDistinct(List<Map<String, Object>> list, int max) {
        Set<String> seen = new HashSet<>();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> item : list) {
            String name = (String) item.get("name");
            if (name != null && seen.add(name)) {
                result.add(item);
                if (result.size() >= max) break;
            }
        }
        return result;
    }

    /** 获取天气 */
    public Map<String, Object> getWeather(String cityCode) {
        String url = baseUrl + "/v3/weather/weatherInfo?key=" + apiKey + "&city=" + encode(cityCode) + "&extensions=all";
        try {
            String body = HttpUtil.get(url);
            JSONObject json = JSONUtil.parseObj(body);
            if (!"1".equals(json.getStr("status"))) return Map.of();
            JSONArray forecasts = json.getJSONArray("forecasts");
            if (forecasts == null || forecasts.isEmpty()) return Map.of();
            return forecasts.getJSONObject(0).toBean(Map.class);
        } catch (Exception e) {
            log.error("高德天气查询异常: {}", e.getMessage());
            return Map.of();
        }
    }

    /** 从高德批量填充景点到数据库 */
    public Map<String, Object> seedDestinations(List<String> cities, boolean clearExisting, int maxPerCity) {
        if (destinationMapper == null) {
            return Map.of("error", "DestinationMapper not available");
        }
        if (clearExisting) {
            destinationMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>());
            log.info("【高德填充】已清空现有景点数据");
        }

        int total = 0;
        Map<String, Integer> cityCounts = new LinkedHashMap<>();

        for (String city : cities) {
            try {
                List<Map<String, Object>> pois = searchPoi("风景名胜", city, 1, 15);
                int saved = 0;
                for (Map<String, Object> poi : pois) {
                    if (saved >= maxPerCity) break;
                    String name = (String) poi.get("name");
                    if (name == null || name.isEmpty()) continue;

                    String poiId = (String) poi.get("id");
                    Map<String, Object> detail = poiId != null ? getPoiDetail(poiId) : Map.of();

                    Destination dest = new Destination();
                    dest.setName(name);
                    dest.setProvince((String) poi.get("province"));
                    dest.setCity(city);
                    dest.setAddress((String) poi.get("address"));
                    dest.setLongitude((BigDecimal) poi.get("longitude"));
                    dest.setLatitude((BigDecimal) poi.get("latitude"));
                    dest.setCategoryId(mapCategoryId((String) poi.get("category")));
                    dest.setThemeIds(",1,2,");
                    dest.setSeasonIds(",1,2,3,4,");

                    String ticket = (String) detail.getOrDefault("ticketInfo", "");
                    if (isEmptyOrBrackets(ticket)) {
                        String cost = (String) poi.get("cost");
                        ticket = (cost != null && !cost.isEmpty()) ? cost + "元" : "";
                    }
                    dest.setPriceRange(ticket.isEmpty() ? "详询景区" : ticket);

                    String openTime = (String) detail.getOrDefault("openTime", "");
                    if (isEmptyOrBrackets(openTime)) {
                        openTime = (String) poi.getOrDefault("openTime", "");
                    }
                    dest.setOpenTime(!openTime.isEmpty() ? openTime : "以景区公告为准");

                    String desc = (String) detail.getOrDefault("description", "");
                    if (isEmptyOrBrackets(desc)) desc = "";
                    if (desc.length() < 30) {
                        String addr = (String) poi.get("address");
                        String rating = (String) poi.get("rating");
                        if (!desc.isEmpty()) desc += "。";
                        desc += name + "位于" + city;
                        if (addr != null && !addr.isEmpty()) desc += addr;
                        desc += "，是当地知名旅游景点";
                        if (rating != null && !rating.isEmpty()) desc += "，高德评分" + rating + "分";
                        desc += "。";
                    }
                    dest.setDescription(desc);

                    String tips = (String) detail.getOrDefault("tips", "");
                    dest.setTips(!isEmptyOrBrackets(tips) ? tips : "建议提前规划行程，避开节假日高峰期。");

                    String imgUrl = (String) detail.get("imageUrl");
                    if (imgUrl == null || imgUrl.isEmpty()) {
                        Object photos = poi.get("photos");
                        if (photos instanceof JSONArray arr && !arr.isEmpty()) {
                            imgUrl = arr.getJSONObject(0).getStr("url", "");
                        }
                    }
                    dest.setImageUrl(fixPhotoUrl(imgUrl));

                    dest.setStatus(1);
                    dest.setViewCount(0);
                    destinationMapper.insert(dest);
                    saved++;
                    total++;
                    Thread.sleep(100);
                }
                cityCounts.put(city, saved);
                log.info("【高德填充】{} 已填充 {} 个景点", city, saved);
            } catch (Exception e) {
                log.warn("【高德填充】{} 失败: {}", city, e.getMessage());
                cityCounts.put(city, 0);
            }
        }

        log.info("【高德填充】完成！共填充 {} 个真实景点数据", total);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("cities", cityCounts);
        return result;
    }

    /** 判断字符串为空或高德返回的占位符（"[]" "{}" "-"） */
    private boolean isEmptyOrBrackets(String s) {
        if (s == null) return true;
        String t = s.trim();
        return t.isEmpty() || "[]".equals(t) || "{}".equals(t) || "-".equals(t);
    }

    /** 修复高德图片 URL：补协议、请求大尺寸 */
    private String fixPhotoUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        String u = url.trim();
        if (!u.startsWith("http")) u = "https:" + u;
        // 高德图片服务器支持尺寸参数
        if (u.contains("store.is.autonavi.com") || u.contains("aos-comment.amap.com")) {
            if (!u.contains("?")) u += "?operate=merge&w=800&h=600";
        }
        return u;
    }

    private Long mapCategoryId(String typeStr) {
        if (typeStr == null) return 1L;
        if (typeStr.contains("风景名胜")) return 1L;
        if (typeStr.contains("博物馆")) return 6L;
        if (typeStr.contains("寺庙") || typeStr.contains("教堂") || typeStr.contains("道观")) return 5L;
        if (typeStr.contains("游乐园") || typeStr.contains("主题公园")) return 3L;
        if (typeStr.contains("古村") || typeStr.contains("古镇")) return 7L;
        if (typeStr.contains("海滩") || typeStr.contains("岛屿")) return 8L;
        if (typeStr.contains("山")) return 9L;
        return 1L;
    }

    private String encode(String s) {
        return s != null ? s : "";
    }
}
