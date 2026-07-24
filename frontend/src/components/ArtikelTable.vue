<script setup lang="ts">
import { RouterLink } from 'vue-router'
import type { Artikel } from '@/types/artikel'
import PlatformStatusBadge from './PlatformStatusBadge.vue'

defineProps<{ items: Artikel[] }>()
const emit = defineEmits<{ delete: [id: string] }>()
</script>

<template>
  <table class="artikel-table">
    <thead>
      <tr>
        <th>Titel</th>
        <th>Status</th>
        <th>Preis</th>
        <th>Plattformen</th>
        <th></th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="item in items" :key="item.id">
        <td>
          <RouterLink :to="`/artikel/${item.id}`">{{ item.title || '(ohne Titel)' }}</RouterLink>
        </td>
        <td>{{ item.status }}</td>
        <td>{{ item.price != null ? `${item.price} €` : '–' }}</td>
        <td>
          <PlatformStatusBadge
            v-for="listing in item.listings"
            :key="listing.id"
            :plattform="listing.plattform"
            :status="listing.status"
            :last-error="listing.lastError"
          />
        </td>
        <td>
          <button type="button" class="delete" @click="emit('delete', item.id)">Löschen</button>
        </td>
      </tr>
      <tr v-if="items.length === 0">
        <td colspan="5" class="empty">Keine Artikel gefunden.</td>
      </tr>
    </tbody>
  </table>
</template>

<style scoped>
.artikel-table {
  width: 100%;
  border-collapse: collapse;
}
th,
td {
  text-align: left;
  padding: 0.6rem;
  border-bottom: 1px solid #eee;
}
.empty {
  text-align: center;
  color: #888;
  padding: 2rem;
}
.delete {
  background: none;
  border: 1px solid #d32f2f;
  color: #d32f2f;
  border-radius: 4px;
  padding: 0.3rem 0.6rem;
  cursor: pointer;
}
</style>
