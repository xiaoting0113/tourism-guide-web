// 高德地图 JS API 加载器

const AMAP_KEY = '13278621c092d3d674beadf0ab3d6ac0'
const AMAP_SECRET = 'f6854c8640376550647b156bcdb888b5' // 安全密钥，在高德控制台获取后填入

let loadPromise = null

export function loadAmap() {
  if (window.AMap) return Promise.resolve(window.AMap)
  if (loadPromise) return loadPromise

  loadPromise = new Promise((resolve, reject) => {
    // 安全密钥必须在 JS API 加载前设置
    if (AMAP_SECRET) {
      window._AMapSecurityConfig = { securityJsCode: AMAP_SECRET }
    }

    const script = document.createElement('script')
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${AMAP_KEY}`
    script.onload = () => {
      // 等待 AMap 对象就绪
      const check = setInterval(() => {
        if (window.AMap && window.AMap.Map) {
          clearInterval(check)
          resolve(window.AMap)
        }
      }, 100)
    }
    script.onerror = () => {
      loadPromise = null
      reject(new Error('高德地图加载失败'))
    }
    document.head.appendChild(script)

    // 加载插件
    if (AMAP_SECRET) {
      const pluginScript = document.createElement('script')
      pluginScript.src = `https://webapi.amap.com/maps?v=2.0&key=${AMAP_KEY}&plugin=AMap.Geolocation,AMap.Driving,AMap.Walking,AMap.Scale,AMap.ToolBar`
      document.head.appendChild(pluginScript)
    }
  })

  return loadPromise
}
