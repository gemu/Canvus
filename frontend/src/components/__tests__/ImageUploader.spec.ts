import { beforeEach, describe, expect, it, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import ImageUploader from '../ImageUploader.vue'

function fakeFileList(files: File[]): FileList {
  const fileList: Record<PropertyKey, unknown> = { length: files.length, item: (i: number) => files[i] ?? null }
  files.forEach((file, index) => {
    fileList[index] = file
  })
  return fileList as unknown as FileList
}

describe('ImageUploader', () => {
  beforeEach(() => {
    URL.createObjectURL = vi.fn(() => 'blob:mock-url')
    URL.revokeObjectURL = vi.fn()
  })

  it('disables the upload button until files are selected', () => {
    const wrapper = mount(ImageUploader)

    expect(wrapper.find('button').attributes('disabled')).toBeDefined()
  })

  it('marks the first preview as the primary image and emits the selected files on submit', async () => {
    const first = new File(['a'], 'a.jpg', { type: 'image/jpeg' })
    const second = new File(['b'], 'b.jpg', { type: 'image/jpeg' })
    const wrapper = mount(ImageUploader)

    const input = wrapper.find('input[type="file"]')
    Object.defineProperty(input.element, 'files', { value: fakeFileList([first, second]) })
    await input.trigger('change')

    const previews = wrapper.findAll('.preview')
    expect(previews).toHaveLength(2)
    expect(previews[0]?.find('.primary-badge').exists()).toBe(true)
    expect(previews[1]?.find('.primary-badge').exists()).toBe(false)

    expect(wrapper.find('button').attributes('disabled')).toBeUndefined()

    await wrapper.find('button').trigger('click')

    expect(wrapper.emitted('upload')).toBeTruthy()
    expect(wrapper.emitted('upload')?.[0]?.[0]).toEqual([first, second])
  })
})
