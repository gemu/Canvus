<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useArtikelStore } from '@/stores/artikel'
import type { ArtikelStatus, Plattform } from '@/types/artikel'
import ArtikelTable from '@/components/ArtikelTable.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'

const store = useArtikelStore()
const statusFilter = ref<ArtikelStatus | ''>('')
const plattformFilter = ref<Plattform | ''>('')
const pendingDeleteId = ref<string | null>(null)

const statuses: ArtikelStatus[] = ['DRAFT', 'ACTIVE', 'SOLD']
const plattformen: Plattform[] = ['EBAY', 'VESTIAIRE_COLLECTIVE', 'VINTED', 'DEPOP', 'KLEINANZEIGEN']

function load() {
  store.fetchList({
    status: statusFilter.value || undefined,
    plattform: plattformFilter.value || undefined,
  })
}

onMounted(load)
watch([statusFilter, plattformFilter], load)

function requestDelete(id: string) {
  pendingDeleteId.value = id
}

async function confirmDelete() {
  if (pendingDeleteId.value) {
    await store.remove(pendingDeleteId.value)
  }
  pendingDeleteId.value = null
}
</script>

<template>
  <section>
    <h1>Artikel-Übersicht</h1>
    <div class="filters">
      <label>
        Status
        <select v-model="statusFilter">
          <option value="">Alle</option>
          <option v-for="s in statuses" :key="s" :value="s">{{ s }}</option>
        </select>
      </label>
      <label>
        Plattform
        <select v-model="plattformFilter">
          <option value="">Alle</option>
          <option v-for="p in plattformen" :key="p" :value="p">{{ p }}</option>
        </select>
      </label>
    </div>

    <p v-if="store.error" class="error">{{ store.error }}</p>
    <p v-if="store.loading">Lädt…</p>

    <ArtikelTable :items="store.items" @delete="requestDelete" />

    <ConfirmDialog
      :open="pendingDeleteId !== null"
      title="Artikel löschen"
      message="Dieser Artikel wird auf allen aktiven Plattformen entfernt. Fortfahren?"
      @confirm="confirmDelete"
      @cancel="pendingDeleteId = null"
    />
  </section>
</template>

<style scoped>
.filters {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
}
label {
  display: flex;
  flex-direction: column;
  font-size: 0.85rem;
  font-weight: 600;
  gap: 0.25rem;
}
select {
  padding: 0.4rem;
  border-radius: 6px;
  border: 1px solid #ccc;
}
.error {
  color: #b71c1c;
}
</style>
