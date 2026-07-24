export type ArtikelStatus = 'DRAFT' | 'ACTIVE' | 'SOLD'
export type Condition = 'NEW' | 'LIKE_NEW' | 'GOOD' | 'FAIR' | 'POOR'
export type Plattform = 'EBAY' | 'VESTIAIRE_COLLECTIVE' | 'VINTED' | 'DEPOP' | 'KLEINANZEIGEN'
export type ListingStatus = 'PENDING' | 'ACTIVE' | 'SOLD' | 'ERROR' | 'DELETED'

export interface ArtikelBild {
  id: string
  url: string
  isPrimary: boolean
}

export interface PlattformListing {
  id: string
  plattform: Plattform
  status: ListingStatus
  externalId: string | null
  url: string | null
  lastError: string | null
  listedAt: string | null
}

export interface Artikel {
  id: string
  title: string | null
  description: string | null
  category: string | null
  brand: string | null
  color: string | null
  material: string | null
  size: string | null
  dimensions: string | null
  condition: Condition | null
  price: number | null
  priceSuggestionMin: number | null
  priceSuggestionMax: number | null
  status: ArtikelStatus
  createdAt: string
  images: ArtikelBild[]
  listings: PlattformListing[]
}

export interface ArtikelUpdateRequest {
  title?: string
  description?: string
  category?: string
  brand?: string
  color?: string
  material?: string
  size?: string
  dimensions?: string
  condition?: Condition
  price?: number
}

export type PlatformFailures = Partial<Record<Plattform, string>>

export interface ArtikelUpdateResponse {
  artikel: Artikel
  platformFailures: PlatformFailures
}

export interface DeleteResponse {
  platformFailures: PlatformFailures
}

export interface UploadResponse {
  artikelId: string
}
