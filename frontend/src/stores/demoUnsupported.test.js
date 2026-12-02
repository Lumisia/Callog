import test from 'node:test'
import assert from 'node:assert/strict'
import { createPinia, setActivePinia } from 'pinia'
import {
  notifyIfDemoUnsupportedResponse,
  rejectDemoUnsupportedFeature,
  showDemoUnsupported,
  useDemoUnsupportedStore,
} from './demoUnsupported.js'

test('an automatic unsupported request rejects without opening a dialog', async () => {
  setActivePinia(createPinia())
  const store = useDemoUnsupportedStore()
  await assert.rejects(rejectDemoUnsupportedFeature(), (error) => error.isDemoUnsupported === true)
  assert.equal(store.isOpen, false)
})

test('an unsupported background response is marked without opening a dialog', () => {
  setActivePinia(createPinia())
  const store = useDemoUnsupportedStore()
  const error = { response: { status: 503 }, config: { url: '/ad/check/jobs' } }
  assert.equal(notifyIfDemoUnsupportedResponse(error), true)
  assert.equal(error.isDemoUnsupported, true)
  assert.equal(store.isOpen, false)
})

test('a service outage on a supported API is not treated as a disabled feature', () => {
  setActivePinia(createPinia())
  const error = { response: { status: 503 }, config: { url: '/dashboard' } }
  assert.equal(notifyIfDemoUnsupportedResponse(error), false)
  assert.equal(error.isDemoUnsupported, undefined)
})

test('an explicit unsupported action can still show its explanation', () => {
  setActivePinia(createPinia())
  showDemoUnsupported()
  assert.equal(useDemoUnsupportedStore().isOpen, true)
})
