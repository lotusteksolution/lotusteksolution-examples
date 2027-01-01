export const projects = [
  {
    id: '42',
    name: 'Storefront Web',
    framework: 'Vite + React Router',
    target: 'Vercel',
    status: 'Healthy',
    basePath: '/',
  },
  {
    id: '73',
    name: 'Billing Portal',
    framework: 'Vite + React Router',
    target: 'Fly.io (Docker + Nginx)',
    status: 'Healthy',
    basePath: '/',
  },
  {
    id: '91',
    name: 'Internal Ops UI',
    framework: 'Vite + React Router',
    target: 'Railway (Nginx)',
    status: 'Deploying',
    basePath: '/',
  },
];

export function findProjectById(projectId) {
  return projects.find((project) => project.id === projectId);
}
