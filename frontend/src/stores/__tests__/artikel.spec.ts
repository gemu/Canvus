import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useArtikelStore } from '../artikel'
import * as artikelApi from '@/api/artikel'
import type { Artikel } from '@/types/artikel'

vi.mock('@/api/artikel')

const mockArtikel: Artikel = {
  id: 'a1',
  title: 'Test Artikel',
  description: 'Beschreibung',
  category: 'Bekleidung',
  brand: 'Marke',
  color: 'Schwarz',
  material: 'Baumwolle',
  size: 'M',
  dimensions: '70x50',
  condition: 'GOOD',
  price: 20,
  priceSuggestionMin: 15,
  priceSuggestionMax: 35,
  status: 'DRAFT',
  createdAt: new Date().toISOString(),
  images: [],
  listings: [],
}

describe('useArtikelStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('fetchList populates items on success', async () => {
    vi.mocked(artikelApi.fetchArtikelList).mockResolvedValue([mockArtikel])
    const store = useArtikelStore()

    await store.fetchList()

    expect(store.items).toEqual([mockArtikel])
    expect(store.loading).toBe(false)
    expect(store.error).toBeNull()
  })

  it('fetchList surfaces the backend error message instead of swallowing it', async () => {
    vi.mocked(artikelApi.fetchArtikelList).mockRejectedValue({
      response: { data: { message: 'Server kaputt' } },
    })
    const store = useArtikelStore()

    await store.fetchList()

    expect(store.items).toEqual([])
    expect(store.loading).toBe(false)
    expect(store.error).toBe('Server kaputt')
  })

  it('upload delegates to the API and returns the new artikel id', async () => {
    vi.mocked(artikelApi.uploadImages).mockResolvedValue({ artikelId: 'new-id' })
    const store = useArtikelStore()
    const file = new File(['x'], 'test.jpg', { type: 'image/jpeg' })

    const id = await store.upload([file])

    expect(id).toBe('new-id')
    expect(artikelApi.uploadImages).toHaveBeenCalledWith([file])
  })

  it('remove deletes the item locally and returns platform failures for the UI to surface', async () => {
    vi.mocked(artikelApi.deleteArtikel).mockResolvedValue({ platformFailures: { EBAY: 'Timeout' } })
    const store = useArtikelStore()
    store.items = [mockArtikel]

    const failures = await store.remove(mockArtikel.id)

    expect(store.items).toEqual([])
    expect(failures).toEqual({ EBAY: 'Timeout' })
  })

  it('update replaces both current and the matching list entry', async () => {
    const updated: Artikel = { ...mockArtikel, title: 'Neuer Titel' }
    vi.mocked(artikelApi.updateArtikel).mockResolvedValue({ artikel: updated, platformFailures: {} })
    const store = useArtikelStore()
    store.items = [mockArtikel]

    await store.update(mockArtikel.id, { title: 'Neuer Titel' })

    expect(store.current).toEqual(updated)
    expect(store.items[0]).toEqual(updated)
  })

  it('regenerateTitle only updates current when it matches the given id', async () => {
    vi.mocked(artikelApi.regenerateTitle).mockResolvedValue('Frischer Titel')
    const store = useArtikelStore()
    store.current = { ...mockArtikel }

    await store.regenerateTitle(mockArtikel.id)

    expect(store.current?.title).toBe('Frischer Titel')
  })
})
