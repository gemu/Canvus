<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useArtikelStore } from '@/stores/artikel'
import { resolveBackendUrl } from '@/api/client'
import type { ArtikelUpdateRequest, Plattform } from '@/types/artikel'
import AttributeForm from '@/components/AttributeForm.vue'
import PlatformStatusBadge from '@/components/PlatformStatusBadge.vue'

const route = useRoute()
const store = useArtikelStore()
const artikelId = computed(() => route.params.id as string)

const saveMessage = ref<string | null>(null)
const listingPlattform = ref<Plattform>('EBAY')
const availablePlattformen: Plattform[] = ['EBAY', 'VESTIAIRE_COLLECTIVE', 'VINTED', 'DEPOP', 'KLEINANZEIGEN']

onMounted(load)

function load() {
  store.fetchOne(artikelId.value)
}

async function handleSave(request: ArtikelUpdateRequest) {
  const failures = await store.update(artikelId.value, request)
  const failedPlattformen = Object.keys(failures)
  saveMessage.value = failedPlattformen.length
    ? `Gespeichert, aber Update fehlgeschlagen auf: ${failedPlattformen.join(', ')}`
    : 'Gespeichert.'
}

async function handleRegenerateTitle() {
  await store.regenerateTitle(artikelId.value)
}

async function handleRegenerateDescription() {
  await store.regenerateDescription(artikelId.value)
}

async function handleRequestListing() {
  await store.requestListing(artikelId.value, listingPlattform.value)
}
</script>

<template>
  <section v-if="store.current">
    <h1>{{ store.current.title || 'Artikel-Entwurf' }}</h1>

    <div class="gallery">
      <img
        v-for="image in store.current.images"
        :key="image.id"
        :src="resolveBackendUrl(image.url)"
        :class="{ primary: image.isPrimary }"
        alt="Artikelbild"
      />
    </div>

    <p v-if="saveMessage" class="save-message">{{ saveMessage }}</p>

    <AttributeForm
      :artikel="store.current"
      @save="handleSave"
      @regenerate-title="handleRegenerateTitle"
      @regenerate-description="handleRegenerateDescription"
    />

    <section class="listings">
      <h2>Plattformen</h2>
      <div class="listing-status">
        <PlatformStatusBadge
          v-for="listing in store.current.listings"
          :key="listing.id"
          :plattform="listing.plattform"
          :status="listing.status"
          :last-error="listing.lastError"
        />
        <span v-if="store.current.listings.length === 0" class="muted">Noch nicht gelistet.</span>
      </div>

      <div class="listing-request">
        <select v-model="listingPlattform">
          <option v-for="p in availablePlattformen" :key="p" :value="p">{{ p }}</option>
        </select>
        <button type="button" @click="handleRequestListing">Auf Plattform listen</button>
      </div>
    </section>
  </section>
  <p v-else-if="store.loading">Lädt…</p>
  <p v-else-if="store.error" class="error">{{ store.error }}</p>
</template>

<style scoped>
.gallery {
  display: flex;
  gap: 0.75rem;
  margin-bottom: 1rem;
  flex-wrap: wrap;
}
.gallery img {
  width: 140px;
  height: 140px;
  object-fit: cover;
  border-radius: 6px;
}
.gallery img.primary {
  outline: 3px solid #1565c0;
}
.save-message {
  color: #2e7d32;
}
.listings {
  margin-top: 2rem;
}
.listing-status {
  margin-bottom: 1rem;
}
.muted {
  color: #888;
}
.listing-request {
  display: flex;
  gap: 0.5rem;
}
select {
  padding: 0.4rem;
  border-radius: 6px;
  border: 1px solid #ccc;
}
button {
  padding: 0.5rem 1rem;
  background: #1565c0;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
.error {
  color: #b71c1c;
}
</style>
