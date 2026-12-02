import { defineStore } from 'pinia'
import { ref } from 'vue'

export const DEMO_UNSUPPORTED_MESSAGE = '데모 사이트이기때문에 해당 기능은 지원이 되지않습니다.'
export const DEMO_FEATURES = Object.freeze({ ai: false, matchingEvaluation: false })

const DISABLED_API_MARKERS = [
  '/aijudge',
  '/ad/check',
  '/ad-analyses',
  '/evaluation/',
  '/matching/evaluation/',
  '/user-profiles/me/profile-image/generate',
  '/ai/frames',
]

export const useDemoUnsupportedStore = defineStore('demoUnsupported', () => {
  const isOpen = ref(false)
  const message = ref(DEMO_UNSUPPORTED_MESSAGE)

  function open(nextMessage = DEMO_UNSUPPORTED_MESSAGE) {
    message.value = nextMessage || DEMO_UNSUPPORTED_MESSAGE
    isOpen.value = true
  }

  function close() {
    isOpen.value = false
  }

  return { isOpen, message, open, close }
})

export function createDemoUnsupportedError(message = DEMO_UNSUPPORTED_MESSAGE) {
  const error = new Error(message)
  error.isDemoUnsupported = true
  error.status = 503
  return error
}

export function showDemoUnsupported(message = DEMO_UNSUPPORTED_MESSAGE) {
  try {
    useDemoUnsupportedStore().open(message)
  } catch (error) {
    console.warn('Demo unsupported dialog is not ready.', error)
  }
}

export function rejectDemoUnsupportedFeature(message = DEMO_UNSUPPORTED_MESSAGE) {
  return Promise.reject(createDemoUnsupportedError(message))
}

export function isDemoUnsupportedApiRequest(url = '') {
  const normalizedUrl = String(url || '')
  const pathname = normalizePathname(normalizedUrl)

  return (
    DISABLED_API_MARKERS.some((marker) => pathname.includes(marker))
    || /^\/campaigns\/[^/]+\/ad-review-requests(?:\/|$)/.test(pathname)
  )
}

export function notifyIfDemoUnsupportedResponse(error) {
  const status = Number(error?.response?.status ?? error?.status)
  const requestUrl = error?.config?.url ?? ''

  if (status !== 503 || !isDemoUnsupportedApiRequest(requestUrl)) {
    return false
  }

  error.isDemoUnsupported = true
  return true
}
function normalizePathname(url) {
  try {
    return new URL(String(url || ''), 'https://callog.local').pathname
  } catch {
    return String(url || '').split('?')[0]
  }
}
