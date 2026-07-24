import { defineStore } from 'pinia'
import * as artikelApi from '@/api/artikel'
import type { Artikel, ArtikelStatus, ArtikelUpdateRequest, Plattform, PlatformFailures } from '@/types/artikel'

interface ArtikelState {
  items: Artikel[]
  current: Artikel | null
  loading: boolean
  error: string | null
}

export const useArtikelStore = defineStore('artikel', {
  state: (): ArtikelState => ({
    items: [],
    current: null,
    loading: false,
    error: null,
  }),
  actions: {
    async fetchList(filters: { status?: ArtikelStatus; plattform?: Plattform } = {}) {
      this.loading = true
      this.error = null
      try {
        this.items = await artikelApi.fetchArtikelList(filters)
      } catch (e) {
        this.error = extractErrorMessage(e)
      } finally {
        this.loading = false
      }
    },

    async fetchOne(id: string) {
      this.loading = true
      this.error = null
      try {
        this.current = await artikelApi.fetchArtikel(id)
      } catch (e) {
        this.error = extractErrorMessage(e)
      } finally {
        this.loading = false
      }
    },

    async upload(images: File[]): Promise<string> {
      const response = await artikelApi.uploadImages(images)
      return response.artikelId
    },

    async update(id: string, request: ArtikelUpdateRequest): Promise<PlatformFailures> {
      const response = await artikelApi.updateArtikel(id, request)
      this.current = response.artikel
      const index = this.items.findIndex((item) => item.id === id)
      if (index !== -1) {
        this.items[index] = response.artikel
      }
      return response.platformFailures
    },

    async remove(id: string): Promise<PlatformFailures> {
      const response = await artikelApi.deleteArtikel(id)
      this.items = this.items.filter((item) => item.id !== id)
      return response.platformFailures
    },

    async regenerateTitle(id: string): Promise<string> {
      const title = await artikelApi.regenerateTitle(id)
      if (this.current && this.current.id === id) {
        this.current.title = title
      }
      return title
    },

    async regenerateDescription(id: string): Promise<string> {
      const description = await artikelApi.regenerateDescription(id)
      if (this.current && this.current.id === id) {
        this.current.description = description
      }
      return description
    },

    async requestListing(artikelId: string, plattform: Plattform) {
      const listing = await artikelApi.requestListing(artikelId, plattform)
      if (this.current && this.current.id === artikelId) {
        this.current.listings.push(listing)
      }
      return listing
    },
  },
})

function extractErrorMessage(e: unknown): string {
  if (e && typeof e === 'object' && 'response' in e) {
    const response = (e as { response?: { data?: { message?: string } } }).response
    if (response?.data?.message) {
      return response.data.message
    }
  }
  return 'Ein unerwarteter Fehler ist aufgetreten'
}
