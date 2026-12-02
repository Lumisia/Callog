<script setup>
import { useDemoUnsupportedStore } from '@/stores/demoUnsupported'

const demoUnsupported = useDemoUnsupportedStore()
</script>

<template>
  <Teleport to="body">
    <div
      v-if="demoUnsupported.isOpen"
      class="demo-unsupported"
      role="presentation"
      @click.self="demoUnsupported.close"
    >
      <section
        class="demo-unsupported__panel"
        role="dialog"
        aria-modal="true"
        aria-labelledby="demo-unsupported-title"
      >
        <header class="demo-unsupported__header">
          <span class="material-symbols-outlined" aria-hidden="true">info</span>
          <h2 id="demo-unsupported-title">지원되지 않는 기능</h2>
        </header>
        <p>{{ demoUnsupported.message }}</p>
        <footer>
          <button type="button" @click="demoUnsupported.close">확인</button>
        </footer>
      </section>
    </div>
  </Teleport>
</template>

<style scoped>
.demo-unsupported {
  position: fixed;
  inset: 0;
  z-index: 10000;
  display: grid;
  place-items: center;
  padding: 24px;
  background: rgba(15, 23, 42, 0.48);
}

.demo-unsupported__panel {
  display: grid;
  width: min(420px, 100%);
  gap: 18px;
  border: 1px solid var(--border-color, #e2e8f0);
  border-radius: 8px;
  background: var(--panel-color, #ffffff);
  color: var(--text-primary, #0f172a);
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.22);
  padding: 22px;
}

.demo-unsupported__header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.demo-unsupported__header span {
  color: var(--color-primary-600, #4f46e5);
  font-size: 24px;
}

.demo-unsupported__header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 900;
  line-height: 1.25;
}

.demo-unsupported__panel p {
  margin: 0;
  color: var(--text-secondary, #475569);
  font-size: 14px;
  font-weight: 700;
  line-height: 1.55;
}

.demo-unsupported__panel footer {
  display: flex;
  justify-content: flex-end;
}

.demo-unsupported__panel button {
  min-width: 72px;
  min-height: 38px;
  border: 1px solid var(--color-primary-600, #4f46e5);
  border-radius: 8px;
  background: var(--color-primary-600, #4f46e5);
  color: #fff;
  cursor: pointer;
  font-size: 14px;
  font-weight: 900;
  padding: 0 16px;
}

.demo-unsupported__panel button:hover {
  background: var(--color-primary-700, #4338ca);
}
</style>