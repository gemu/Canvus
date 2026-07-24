<script setup lang="ts">
defineProps<{
  min: number | null
  max: number | null
}>()
</script>

<template>
  <div v-if="min !== null || max !== null" class="suggestion">
    <span class="label">KI-Preisvorschlag (Orientierung, kein Marktdaten-Livewert):</span>
    <span class="range">{{ min ?? '?' }}€ – {{ max ?? '?' }}€</span>
  </div>
  <div v-else class="suggestion muted">Kein Preisvorschlag verfügbar</div>
</template>

<style scoped>
.suggestion {
  background: #fff8e1;
  border: 1px solid #ffe082;
  border-radius: 6px;
  padding: 0.5rem 0.75rem;
  font-size: 0.85rem;
}
.suggestion.muted {
  background: #f5f5f5;
  border-color: #e0e0e0;
  color: #666;
}
.label {
  display: block;
  font-weight: 600;
  margin-bottom: 0.15rem;
}
.range {
  font-size: 1.1rem;
}
</style>
