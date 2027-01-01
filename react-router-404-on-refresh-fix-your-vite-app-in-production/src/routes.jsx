import App from './App';
import DashboardPage from './pages/DashboardPage';
import NotFoundPage from './pages/NotFoundPage';
import ProjectSettingsPage from './pages/ProjectSettingsPage';
import ProjectsPage from './pages/ProjectsPage';
import UserProfilePage from './pages/UserProfilePage';

export const routes = [
  {
    path: '/',
    Component: App,
    children: [
      { index: true, Component: DashboardPage },
      { path: 'dashboard', Component: DashboardPage },
      {
        path: 'projects',
        children: [
          { index: true, Component: ProjectsPage },
          { path: ':projectId/settings', Component: ProjectSettingsPage },
        ],
      },
      { path: 'users/:handle', Component: UserProfilePage },
      { path: '*', Component: NotFoundPage },
    ],
  },
];
