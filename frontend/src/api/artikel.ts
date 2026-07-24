import { apiClient } from './client'
import type {
  Artikel,
  ArtikelStatus,
  ArtikelUpdateRequest,
  ArtikelUpdateResponse,
  DeleteResponse,
  Plattform,
  PlattformListing,
  UploadResponse,
} from '@/types/artikel'

export async function fetchArtikelList(
  filters: { status?: ArtikelStatus; plattform?: Plattform } = {},
): Promise<Artikel[]> {
  const { data } = await apiClient.get<Artikel[]>('/artikel', { params: filters })
  return data
}

export async function fetchArtikel(id: string): Promise<Artikel> {
  const { data } = await apiClient.get<Artikel>(`/artikel/${id}`)
  return data
}

export async function uploadImages(images: File[]): Promise<UploadResponse> {
  const formData = new FormData()
  images.forEach((image) => formData.append('images', image))
  const { data } = await apiClient.post<UploadResponse>('/artikel/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  return data
}

export async function updateArtikel(id: string, request: ArtikelUpdateRequest): Promise<ArtikelUpdateResponse> {
  const { data } = await apiClient.put<ArtikelUpdateResponse>(`/artikel/${id}`, request)
  return data
}

export async function deleteArtikel(id: string): Promise<DeleteResponse> {
  const { data } = await apiClient.delete<DeleteResponse>(`/artikel/${id}`, { params: { confirm: true } })
  return data
}

export async function regenerateTitle(id: string): Promise<string> {
  const { data } = await apiClient.post<{ title: string }>(`/artikel/${id}/regenerate-title`)
  return data.title
}

export async function regenerateDescription(id: string): Promise<string> {
  const { data } = await apiClient.post<{ description: string }>(`/artikel/${id}/regenerate-description`)
  return data.description
}

export async function requestListing(artikelId: string, plattform: Plattform): Promise<PlattformListing> {
  const { data } = await apiClient.post<PlattformListing>(`/artikel/${artikelId}/listings`, { plattform })
  return data
}

export async function fetchListings(artikelId: string): Promise<PlattformListing[]> {
  const { data } = await apiClient.get<PlattformListing[]>(`/artikel/${artikelId}/listings`)
  return data
}
