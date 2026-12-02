
<script setup>
import Sidebar from './components/Sidebar.vue';
import Topbar from './components/Topbar.vue';
import { useRoute } from 'vue-router';

const route = useRoute();
</script>

<template>
    <div class="app">
        <Sidebar />

        <main class="main-content">
            <Topbar
                :titulo="route.meta.titulo || 'Painel Principal'"
                :descricao="route.meta.descricao || 'Bem-vindo ao sistema Jasmy'"
            />

            <RouterView />
        </main>
    </div>
</template>

<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    font-family: Arial, sans-serif;
    background: #f3f6fa;
    color: #263449;
}

.app {
    display: flex;
    min-height: 100vh;
}

.main-content {
    flex: 1;
    min-width: 0;
}

@media (max-width: 650px) {
    .app {
        flex-direction: column;
    }
}
</style>
