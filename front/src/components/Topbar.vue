
<script setup>
defineProps({
    titulo: {
        type: String,
        default: 'Painel Principal'
    },
    descricao: {
        type: String,
        default: 'Bem-vindo ao sistema Jasmy'
    }
});
</script>

<template>
    <header class="topbar">

        <div class="page-info">
            <h3>{{ titulo }}</h3>
            <p>{{ descricao }}</p>
        </div>

        <div class="user">
            <button class="notification">
                🔔
            </button>

            <div class="user-info">
                <strong>Administrador</strong>
                <small>Gestor escolar</small>
            </div>

            <div class="avatar">
                A
            </div>
        </div>

    </header>
</template>

<style scoped>
.topbar {
    background: white;
    padding: 20px 30px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    box-shadow: 0 2px 8px #00000008;
}

.page-info h3 {
    margin-bottom: 5px;
    color: #263449;
}

.page-info p {
    color: #8995a5;
    font-size: 13px;
}

.user {
    display: flex;
    align-items: center;
    gap: 15px;
}

.notification {
    border: none;
    background: transparent;
    font-size: 20px;
    cursor: pointer;
}

.user-info strong,
.user-info small {
    display: block;
}

.user-info strong {
    font-size: 13px;
    color: #263449;
}

.user-info small {
    color: #8995a5;
    margin-top: 4px;
}

.avatar {
    width: 38px;
    height: 38px;
    border-radius: 50%;
    background: #2563eb;
    color: white;
    display: flex;
    justify-content: center;
    align-items: center;
    font-weight: bold;
}
</style>
