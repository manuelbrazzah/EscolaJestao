
import { createRouter, createWebHistory } from 'vue-router';

import Dashboard from '../views/Dashboard.vue';
import Alunos from '../views/alunos.vue';
import Professores from '../views/professores.vue';
import Cursos from '../views/curso.vue';
import Precario from '../views/precario.vue';
import Matriculas from '../views/matricula.vue';

const routes = [
    {
        path: '/',
        name: 'Dashboard',
        component: Dashboard,
        meta: {
            titulo: 'Painel Principal',
            descricao: 'Bem-vindo ao sistema Jasmy'
        }
    },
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
        component: Dashboard,
        meta: { titulo: 'Matrículas', descricao: 'Gestão de matrículas' }
    },
    {
        path: '/turmas',
        name: 'Turmas',
        component: Dashboard,
        meta: { titulo: 'Turmas', descricao: 'Gestão de turmas' }
    },
    {
        path: '/professores',
        name: 'Professores',
        component: Professores,
        meta: { titulo: 'Professores', descricao: 'Gestão de professores' }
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
        title: 'Gestão de Preçário',
        description: 'Configuração dos preços de matrícula e confirmação'
    }
},
  {
    path: '/matriculas',
    name: 'Matriculas',
    component: Matriculas
 },
    {
        path: '/disciplinas',
        name: 'Disciplinas',
        component: Dashboard,
        meta: { titulo: 'Disciplinas', descricao: 'Gestão de disciplinas' }
    },
    {
        path: '/pagamentos',
        name: 'Pagamentos',
        component: Dashboard,
        meta: { titulo: 'Pagamentos', descricao: 'Gestão de pagamentos' }
    },
    {
        path: '/definicoes',
        name: 'Definicoes',
        component: Dashboard,
        meta: { titulo: 'Definições', descricao: 'Configurações do sistema' }
    },
  
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

export default router;
