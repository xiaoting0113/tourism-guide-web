<template>
  <div class="guide-edit">
    <h2>{{ isEdit ? '编辑攻略' : '发布攻略' }}</h2>
    <el-form :model="form" :rules="rules" ref="formRef" label-width="80px" style="max-width:800px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="攻略标题" />
      </el-form-item>
      <el-form-item label="关联景点">
        <el-input v-model="form.destinationId" placeholder="景点ID（可选）" />
      </el-form-item>
      <el-form-item label="标签">
        <el-input v-model="form.tags" placeholder="如：北京,历史文化,故宫" />
      </el-form-item>
      <el-form-item label="封面图">
        <el-input v-model="form.coverImage" placeholder="封面图片URL" />
      </el-form-item>
      <el-form-item label="内容" prop="content">
        <el-input v-model="form.content" type="textarea" :rows="15" placeholder="攻略正文（支持HTML）" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="loading" @click="submit">发 布</el-button>
        <el-button @click="$router.back()">取 消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { saveGuide, updateGuide, getGuideDetail } from '../api/guide'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const isEdit = ref(!!route.params.id)
const formRef = ref(null)
const form = reactive({ title: '', content: '', destinationId: '', tags: '', coverImage: '' })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

onMounted(async () => {
  if (route.params.id) {
    try {
      const res = await getGuideDetail(route.params.id)
      const g = res.data?.guide
      if (g) Object.assign(form, g)
    } catch (e) {
      ElMessage.error('加载攻略数据失败')
    }
  }
})

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    if (isEdit.value) {
      await updateGuide({ ...form, id: Number(route.params.id) })
    } else {
      await saveGuide(form)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '发布成功')
    router.push('/guide')
  } catch (e) {
    ElMessage.error('保存失败，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.guide-edit h2 { margin-bottom: 20px; }
</style>
