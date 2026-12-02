import { rejectDemoUnsupportedFeature } from '@/stores/demoUnsupported'

export const startEvaluation = async () => rejectDemoUnsupportedFeature()
export const getEvaluationResult = async () => rejectDemoUnsupportedFeature()
export const collectEvaluation = async () => rejectDemoUnsupportedFeature()

export default {
  startEvaluation,
  getEvaluationResult,
  collectEvaluation,
}
