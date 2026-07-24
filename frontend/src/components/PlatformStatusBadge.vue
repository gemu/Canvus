<script setup lang="ts">
import type { ListingStatus, Plattform } from '@/types/artikel'

const props = defineProps<{
  plattform: Plattform
  status: ListingStatus
  lastError?: string | null
}>()

const statusLabel: Record<ListingStatus, string> = {
  PENDING: 'Ausstehend',
  ACTIVE: 'Aktiv',
  SOLD: 'Verkauft',
  ERROR: 'Fehler',
  DELETED: 'Entfernt',
}
</script>

<template>
  <span class="badge" :class="props.status.toLowerCase()" :title="props.lastError ?? undefined">
    {{ props.plattform }}: {{ statusLabel[props.status] }}
  </span>
</template>

<style scoped>
.badge {
  display: inline-block;
  padding: 0.15rem 0.5rem;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 600;
  margin-right: 0.35rem;
}
.pending {
  background: #fff3cd;
  color: #856404;
}
.active {
  background: #d4edda;
  color: #155724;
}
.sold {
  background: #cce5ff;
  color: #004085;
}
.error {
  background: #f8d7da;
  color: #721c24;
}
.deleted {
  background: #e2e3e5;
  color: #383d41;
}
</style>
