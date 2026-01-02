<template>
  <div class="upload-page">
    <h1 class="page-title">文件上传</h1>
    <p class="page-description">支持大型文件的分片上传和断点续传</p>
    
    <FileUploader />
  </div>
</template>

<script>
import FileUploader from './FileUploader.vue'

export default {
  name: 'FileUploadPage',
  components: {
    FileUploader
  }
}
</script>

<style scoped>
.upload-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 2rem;
}

.page-title {
  font-size: 2rem;
  margin-bottom: 1rem;
  color: var(--text-color);
  text-align: center;
}

.page-description {
  font-size: 1.1rem;
  color: var(--text-color);
  text-align: center;
  margin-bottom: 2rem;
  opacity: 0.8;
}
</style>