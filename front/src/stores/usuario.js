
import { defineStore } from 'pinia';
import axios from 'axios';
import { useAuthStore } from './auth';

export const useUsuariosStore = defineStore('usuarios', {
    state: () => ({
        usuarios: [],
        carregando: false,
        erro: null
    }),

    actions: {
        async listar() {
            this.carregando = true;
            this.erro = null;

            try {
                const authStore = useAuthStore();

                const resposta = await axios.get(
                    'http://localhost:3000/usuarios',
                    {
                        headers: {
                            Authorization: `Bearer ${authStore.token}`
                        }
                    }
                );

                this.usuarios = resposta.data;

                return resposta.data;

            } catch (error) {
                this.erro = error.response?.data?.mensagem
                    || 'Erro ao consultar utilizadores.';

                throw error;

            } finally {
                this.carregando = false;
            }
        }
    }
});
