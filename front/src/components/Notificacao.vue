
<script setup>
import { ref, onBeforeUnmount } from 'vue';

const mostrar = ref(false);
const mensagem = ref('');
const tipo = ref('sucesso');

let temporizador;

function notificar(texto, tipoMensagem = 'sucesso') {
    mensagem.value = texto;
    tipo.value = tipoMensagem;
    mostrar.value = true;

    clearTimeout(temporizador);

    temporizador = setTimeout(() => {
        mostrar.value = false;
    }, 4000);
}

function fechar() {
    mostrar.value = false;
    clearTimeout(temporizador);
}

defineExpose({ notificar });

onBeforeUnmount(() => {
    clearTimeout(temporizador);
});
</script>

<template>
 
    <Transition name="notificacao">
        <div
            v-if="mostrar"
            class="notificacao"
            :class="tipo"
        >
            <div class="icone">
                <span v-if="tipo === 'sucesso'">✓</span>
                <span v-else>!</span>
            </div>

            <div class="conteudo">
                <strong>
                    {{ tipo === 'sucesso' ? 'Sucesso!' : 'Erro!' }}
                </strong>

                <p>{{ mensagem }}</p>
            </div>

            <button class="fechar" @click="fechar">
                ×
            </button>
        </div>
    </Transition>

</template>

<style scoped>
.notificacao {
    position: fixed;
    top: 25px;
    right: 25px;
    z-index: 9999;
    display: flex;
    align-items: center;
    gap: 13px;
    width: 350px;
    padding: 17px;
    border-radius: 12px;
    background: white;
    box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
    border-left: 5px solid;
}

.sucesso {
    border-color: #22a06b;
}

.erro {
    border-color: #dc4444;
}

.icone {
    width: 38px;
    height: 38px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    font-size: 22px;
    font-weight: bold;
}

.sucesso .icone {
    background: #e5f7ed;
    color: #22a06b;
}

.erro .icone {
    background: #fdeaea;
    color: #dc4444;
}

.conteudo {
    flex: 1;
}

.conteudo strong {
    display: block;
    font-size: 14px;
    color: #193e53;
}

.conteudo p {
    margin: 4px 0 0;
    font-size: 12px;
    color: #687782;
}

.fechar {
    border: none;
    background: transparent;
    font-size: 23px;
    color: #89949c;
    cursor: pointer;
}

.notificacao-enter-active,
.notificacao-leave-active {
    transition: all 0.3s ease;
}

.notificacao-enter-from,
.notificacao-leave-to {
    opacity: 0;
    transform: translateX(30px);
}
</style>
