
import { defineStore } from 'pinia';
import axios from 'axios';

export const useAuthStore = defineStore('auth', {
    
    state: () => ({
        usuario: null,
        token: localStorage.getItem('token'),
        carregando: false,
        erro: null
    }),

    actions: {
       






            
        }
    }
);
