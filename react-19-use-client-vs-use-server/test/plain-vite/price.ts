'use server'

export async function getPrice() {
  const apiKey = 'MY-SECRET-KEY'
  return `price loaded with ${apiKey}`
}
