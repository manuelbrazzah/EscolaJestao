
import { createRouter, createWebHistory } from 'vue-router';

import Dashboard from '../views/Dashboard.vue';
import Alunos from '../views/alunos.vue';
import Trabalhadores from '../views/trabalhadores.vue';
import Cursos from '../views/curso.vue';
import Precario from '../views/precario.vue';
import Matriculas from '../views/matricula.vue';
import Login from '../views/Login.vue';
import CriarConta from '../views/CriarConta.vue';
import RecuperarSenha from '../views/RecuperarSenha.vue';
import Usuarios from '../views/usuario.vue';

// Módulo Financeiro

import Financeiro from '../views/financeiro/Financeiro.vue';
import Entradas from '../views/financeiro/Entradas.vue';
import Saidas from '../views/financeiro/Saidas.vue'
import PagamentosEscolar from '../views/financeiro/PagamentosEscolar.vue'
import Salarios from '../views/financeiro/GestaoSalarial.vue'

const routes = [

    // Páginas públicas
    {
        path: '/login',
        name: 'Login',
        component: Login,
        meta: { publica: true }
    },
    {
        path: '/criar-conta',
        name: 'CriarConta',
        component: CriarConta,
        meta: { publica: true }
    },
    {
        path: '/recuperar-senha',
        name: 'RecuperarSenha',
        component: RecuperarSenha,
        meta: { publica: true }
    },

    // Painel principal
    {
        path: '/',
        name: 'Dashboard',
        component: Dashboard,
        meta: {
            titulo: 'Painel Principal',
            descricao: 'Bem-vindo ao sistema Jasmy'
        }
    },

    // Gestão de utilizadores
    {
        path: '/usuarios',
        name: 'Utilizadores',
        component: Usuarios,
        meta: {
            titulo: 'Gestão de Utilizadores',
            descricao: 'Administração de contas e permissões'
        }
    },

    // Gestão escolar
    {
        path: '/alunos',
        name: 'Alunos',
        component: Alunos,
        meta: {
            titulo: 'Gestão de Alunos',
            descricao: 'Registo e gestão dos alunos da escola'
        }
    },
    {
        path: '/matriculas',
        name: 'Matriculas',
        component: Matriculas,
        meta: {
            titulo: 'Gestão de Matrículas',
            descricao: 'Registo e gestão de matrículas'
        }
    },
    {
        path: '/turmas',
        name: 'Turmas',
        component: Dashboard,
        meta: {
            titulo: 'Turmas',
            descricao: 'Gestão de turmas'
        }
    },
    {
        path: '/trabalhadores',
        name: 'Trabalhadores',
        component: Trabalhadores,
        meta: {
            titulo: 'trabalhadores',
            descricao: 'Gestão de trabalhadores'
        }
    },
    {
        path: '/cursos',
        name: 'Cursos',
        component: Cursos,
        meta: {
            titulo: 'Gestão de Cursos',
            descricao: 'Registo e gestão dos cursos do II Ciclo'
        }
    },
    {
        path: '/precario',
        name: 'Precario',
        component: Precario,
        meta: {
            titulo: 'Gestão de Preçário',
            descricao: 'Configuração dos preços de matrícula e confirmação'
        }
    },
    {
        path: '/disciplinas',
        name: 'Disciplinas',
        component: Dashboard,
        meta: {
            titulo: 'Disciplinas',
            descricao: 'Gestão de disciplinas'
        }
    },

    // Módulo Financeiro
    {
        path: '/pagamentos',
        name: 'Financeiro',
        component: Financeiro,
        meta: {
            titulo: 'Gestão Financeira',
            descricao: 'Controlo de entradas, saídas e situação financeira da escola'
        }
    },
    {
    path: '/pagamentos/entradas',
    name: 'Entradas',
    component: Entradas,
    meta: {
        titulo: 'Registar Entrada',
        descricao: 'Registo e controlo das receitas da instituição'
    }
},
   
   {
  path: '/pagamentos/saidas',
  name: 'Saidas',
  component: Saidas,
  meta: {
    titulo: 'Registo de Saídas',
    descricao: 'Registo e controlo das despesas da instituição'
  }
},

 {
  path: '/pagamentos/escolares',
  name: 'PagamentosEscolar',
  component: PagamentosEscolar,
  meta: {
    titulo: ' Controlo de PagamentosEscolar',
    descricao: 'Registo e controlo das despesas da instituição'
  }
},

{
  path: '/pagamentos/salarios',
  name: 'Salarios',
  component: Salarios,
  meta: {
    titulo: ' Controlo de salarios',
    descricao: 'Registo e controlo das despesas da instituição'
  }
},

    // Definições
    {
        path: '/definicoes',
        name: 'Definicoes',
        component: Dashboard,
        meta: {
            titulo: 'Definições',
            descricao: 'Configurações do sistema'
        }
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

// Protecção das páginas privadas
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token');

    if (!to.meta.publica && !token) {
        next('/login');
        return;
    }

    next();
});

export default router;
