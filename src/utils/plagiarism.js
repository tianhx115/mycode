const STOP_WORDS = new Set(['的', '了', '和', '是', '在', '与', '及', '并', '对', '有', '为', '将'])

function tokenize(text) {
  const raw = (text || '')
    .toLowerCase()
    .replace(/[^\u4e00-\u9fa5a-z0-9\s]/g, ' ')
    .split(/\s+/)
    .filter(Boolean)
  return raw.filter((token) => !STOP_WORDS.has(token))
}

function hash64(token) {
  let hash = 1469598103934665603n
  const prime = 1099511628211n
  for (const ch of token) {
    hash ^= BigInt(ch.codePointAt(0))
    hash *= prime
  }
  return BigInt.asUintN(64, hash)
}

export function simHash(text) {
  const tokens = tokenize(text)
  const bits = new Array(64).fill(0)
  for (const token of tokens) {
    const h = hash64(token)
    for (let i = 0n; i < 64n; i++) {
      const bit = (h >> i) & 1n
      bits[Number(i)] += bit === 1n ? 1 : -1
    }
  }
  let result = 0n
  for (let i = 0; i < 64; i++) {
    if (bits[i] > 0) {
      result |= 1n << BigInt(i)
    }
  }
  return result
}

export function hammingDistance(a, b) {
  let x = BigInt.asUintN(64, a ^ b)
  let count = 0
  while (x) {
    x &= x - 1n
    count++
  }
  return count
}

function toVector(text) {
  const map = new Map()
  for (const token of tokenize(text)) {
    map.set(token, (map.get(token) || 0) + 1)
  }
  return map
}

export function cosineSimilarity(textA, textB) {
  const vecA = toVector(textA)
  const vecB = toVector(textB)
  const words = new Set([...vecA.keys(), ...vecB.keys()])
  let dot = 0
  let normA = 0
  let normB = 0
  for (const word of words) {
    const a = vecA.get(word) || 0
    const b = vecB.get(word) || 0
    dot += a * b
    normA += a * a
    normB += b * b
  }
  if (!normA || !normB) {
    return 0
  }
  return dot / (Math.sqrt(normA) * Math.sqrt(normB))
}
