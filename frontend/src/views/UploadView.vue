<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useArtikelStore } from '@/stores/artikel'
import ImageUploader from '@/components/ImageUploader.vue'

const router = useRouter()
const store = useArtikelStore()

async function handleUpload(files: File[]) {
  const artikelId = await store.upload(files)
  router.push(`/artikel/${artikelId}`)
}
</script>

<template>
  <section>
    <h1>Neuen Artikel anlegen</h1>
    <p>Lade ein oder mehrere Bilder hoch. Das erste Bild wird als Hauptbild markiert.</p>
    <ImageUploader @upload="handleUpload" />
  </section>
</template>
