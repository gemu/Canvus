import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import PriceSuggestionBadge from '../PriceSuggestionBadge.vue'

describe('PriceSuggestionBadge', () => {
  it('labels the suggested range as orientation only, never a live market value', () => {
    const wrapper = mount(PriceSuggestionBadge, { props: { min: 15, max: 35 } })

    expect(wrapper.text()).toContain('15')
    expect(wrapper.text()).toContain('35')
    expect(wrapper.text()).toContain('Orientierung')
    expect(wrapper.text()).toContain('kein Marktdaten-Livewert')
  })

  it('shows a fallback message when no suggestion is available', () => {
    const wrapper = mount(PriceSuggestionBadge, { props: { min: null, max: null } })

    expect(wrapper.text()).toContain('Kein Preisvorschlag verfügbar')
  })
})
