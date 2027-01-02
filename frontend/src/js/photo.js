const MAX_SIDE = 1600

// Pozele de pe telefon depasesc des limita de 2 MB a backend-ului, asa ca le micsoram inainte
// de trimitere. Redesenarea sterge si locatia GPS ascunsa in fisier.
export async function shrinkPhoto(file) {
  let bitmap
  try {
    bitmap = await createImageBitmap(file)
  } catch {
    return null // nu e o imagine pe care browserul o poate citi
  }
  const scale = Math.min(1, MAX_SIDE / Math.max(bitmap.width, bitmap.height))
  const canvas = document.createElement('canvas')
  canvas.width = Math.round(bitmap.width * scale)
  canvas.height = Math.round(bitmap.height * scale)
  canvas.getContext('2d').drawImage(bitmap, 0, 0, canvas.width, canvas.height)
  return new Promise((resolve) => canvas.toBlob(resolve, 'image/jpeg', 0.85))
}
