import { api } from './api.js'

export const PHOTO_TYPES = ['image/jpeg', 'image/png', 'image/webp']
const MAX_SIDE = 1600   // pixels; enough for the product page

// Draws the photo again, smaller: 10 MB from a phone become a few hundred KB.
// The new file has only the picture, without hidden details like the place where it was taken.
export async function preparePhoto(file) {
  if (!PHOTO_TYPES.includes(file.type)) {
    throw new Error(`“${file.name}” isn't a photo we can use. Choose a JPG, PNG or WebP file.`)
  }
  let picture
  try {
    picture = await createImageBitmap(file)
  } catch {
    throw new Error(`“${file.name}” can't be opened. It may be damaged, so try another photo.`)
  }

  const scale = Math.min(1, MAX_SIDE / Math.max(picture.width, picture.height))
  const canvas = document.createElement('canvas')
  canvas.width = Math.max(1, Math.round(picture.width * scale))
  canvas.height = Math.max(1, Math.round(picture.height * scale))
  const pen = canvas.getContext('2d')
  pen.fillStyle = '#fff'   // JPG can't be transparent; without this, transparent parts turn black
  pen.fillRect(0, 0, canvas.width, canvas.height)
  pen.drawImage(picture, 0, 0, canvas.width, canvas.height)
  picture.close()

  return new Promise((resolve, reject) => {
    canvas.toBlob(
      (blob) => (blob ? resolve(blob) : reject(new Error("This photo couldn't be prepared. Try another one."))),
      'image/jpeg',
      0.85,
    )
  })
}

// sends the photo to the backend and gives back its address: /api/images/....jpg
export async function uploadPhoto(blob) {
  const body = new FormData()
  body.append('file', blob, 'photo.jpg')
  return (await api('/seller/images', { method: 'POST', body })).url
}
