<script setup lang="ts">
import { ref } from 'vue'

const emit = defineEmits<{
  upload: [files: File[]]
}>()

const files = ref<File[]>([])
const previews = ref<string[]>([])

function onFilesSelected(event: Event) {
  const input = event.target as HTMLInputElement
  if (!input.files) return
  files.value = Array.from(input.files)
  previews.value.forEach((url) => URL.revokeObjectURL(url))
  previews.value = files.value.map((file) => URL.createObjectURL(file))
}

function submit() {
  if (files.value.length === 0) return
  emit('upload', files.value)
}
</script>

<template>
  <div class="uploader">
    <input type="file" accept="image/*" multiple @change="onFilesSelected" />
    <div v-if="previews.length" class="previews">
      <div v-for="(src, index) in previews" :key="src" class="preview">
        <img :src="src" :alt="`Bild ${index + 1}`" />
        <span v-if="index === 0" class="primary-badge">Hauptbild</span>
      </div>
    </div>
    <button type="button" :disabled="files.length === 0" @click="submit">
      Hochladen &amp; Artikel anlegen
    </button>
  </div>
</template>

<style scoped>
.uploader {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}
.previews {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}
.preview {
  position: relative;
  width: 120px;
  height: 120px;
}
.preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 6px;
}
.primary-badge {
  position: absolute;
  bottom: 4px;
  left: 4px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  font-size: 0.7rem;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
}
button {
  align-self: flex-start;
  padding: 0.6rem 1.2rem;
  background: #1565c0;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
button:disabled {
  background: #b0bec5;
  cursor: not-allowed;
}
</style>
