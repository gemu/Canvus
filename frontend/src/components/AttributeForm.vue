<script setup lang="ts">
import { reactive, watch } from 'vue'
import type { Artikel, ArtikelUpdateRequest, Condition } from '@/types/artikel'
import PriceSuggestionBadge from './PriceSuggestionBadge.vue'

const props = defineProps<{ artikel: Artikel }>()
const emit = defineEmits<{
  save: [request: ArtikelUpdateRequest]
  'regenerate-title': []
  'regenerate-description': []
}>()

const conditions: Condition[] = ['NEW', 'LIKE_NEW', 'GOOD', 'FAIR', 'POOR']
const conditionLabels: Record<Condition, string> = {
  NEW: 'Neu',
  LIKE_NEW: 'Wie neu',
  GOOD: 'Gut',
  FAIR: 'In Ordnung',
  POOR: 'Gebraucht',
}

const form = reactive<ArtikelUpdateRequest>(toFormValues(props.artikel))

watch(
  () => props.artikel,
  (artikel) => Object.assign(form, toFormValues(artikel)),
)

function toFormValues(artikel: Artikel): ArtikelUpdateRequest {
  return {
    title: artikel.title ?? '',
    description: artikel.description ?? '',
    category: artikel.category ?? '',
    brand: artikel.brand ?? '',
    color: artikel.color ?? '',
    material: artikel.material ?? '',
    size: artikel.size ?? '',
    dimensions: artikel.dimensions ?? '',
    condition: artikel.condition ?? undefined,
    price: artikel.price ?? undefined,
  }
}

function save() {
  emit('save', { ...form })
}
</script>

<template>
  <form class="attribute-form" @submit.prevent="save">
    <div class="field-row">
      <label>
        Titel
        <input v-model="form.title" type="text" maxlength="80" />
      </label>
      <button type="button" class="link" @click="emit('regenerate-title')">Titel neu generieren</button>
    </div>

    <div class="field-row">
      <label>
        Beschreibung
        <textarea v-model="form.description" rows="5"></textarea>
      </label>
      <button type="button" class="link" @click="emit('regenerate-description')">
        Beschreibung neu generieren
      </button>
    </div>

    <div class="grid">
      <label>Kategorie <input v-model="form.category" type="text" /></label>
      <label>Marke <input v-model="form.brand" type="text" /></label>
      <label>Farbe <input v-model="form.color" type="text" /></label>
      <label>Material <input v-model="form.material" type="text" /></label>
      <label>Größe <input v-model="form.size" type="text" /></label>
      <label>Maße <input v-model="form.dimensions" type="text" /></label>
      <label>
        Zustand
        <select v-model="form.condition">
          <option :value="undefined">–</option>
          <option v-for="c in conditions" :key="c" :value="c">{{ conditionLabels[c] }}</option>
        </select>
      </label>
      <label>Preis (€) <input v-model.number="form.price" type="number" step="0.01" min="0" /></label>
    </div>

    <PriceSuggestionBadge :min="artikel.priceSuggestionMin" :max="artikel.priceSuggestionMax" />

    <button type="submit" class="save">Speichern</button>
  </form>
</template>

<style scoped>
.attribute-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  max-width: 640px;
}
label {
  display: flex;
  flex-direction: column;
  font-size: 0.85rem;
  font-weight: 600;
  gap: 0.25rem;
}
input,
textarea,
select {
  font: inherit;
  padding: 0.5rem;
  border-radius: 6px;
  border: 1px solid #ccc;
}
.field-row {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  align-items: flex-start;
}
.grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0.75rem;
}
.link {
  background: none;
  border: none;
  color: #1565c0;
  cursor: pointer;
  padding: 0;
  font-size: 0.8rem;
  text-decoration: underline;
}
.save {
  align-self: flex-start;
  padding: 0.6rem 1.4rem;
  background: #2e7d32;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 600;
}
</style>
