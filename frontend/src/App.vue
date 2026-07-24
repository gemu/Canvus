<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <header class="app-header">
    <h1 class="brand">ResellHub</h1>
    <nav>
      <RouterLink to="/dashboard">Übersicht</RouterLink>
      <RouterLink to="/upload">Neuer Artikel</RouterLink>
    </nav>
  </header>
  <main class="app-main">
    <RouterView />
  </main>
</template>

<style scoped>
.app-header {
  display: flex;
  align-items: center;
  gap: 2rem;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid #eee;
}
.brand {
  font-size: 1.25rem;
  margin: 0;
}
nav {
  display: flex;
  gap: 1rem;
}
nav a {
  text-decoration: none;
  color: #1565c0;
  font-weight: 600;
}
nav a.router-link-active {
  text-decoration: underline;
}
.app-main {
  padding: 1.5rem;
  max-width: 960px;
  margin: 0 auto;
}
</style>
