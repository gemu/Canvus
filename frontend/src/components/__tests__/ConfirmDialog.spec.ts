import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import ConfirmDialog from '../ConfirmDialog.vue'

describe('ConfirmDialog', () => {
  it('does not render the dialog when closed (delete must stay gated behind confirmation)', () => {
    const wrapper = mount(ConfirmDialog, {
      props: { open: false, title: 'Löschen', message: 'Sicher?' },
    })

    expect(wrapper.find('.dialog').exists()).toBe(false)
  })

  it('renders and emits confirm/cancel when open', async () => {
    const wrapper = mount(ConfirmDialog, {
      props: { open: true, title: 'Artikel löschen', message: 'Sicher?' },
    })

    expect(wrapper.find('.dialog').exists()).toBe(true)

    await wrapper.find('button.danger').trigger('click')
    expect(wrapper.emitted('confirm')).toHaveLength(1)

    await wrapper.find('button.secondary').trigger('click')
    expect(wrapper.emitted('cancel')).toHaveLength(1)
  })
})
