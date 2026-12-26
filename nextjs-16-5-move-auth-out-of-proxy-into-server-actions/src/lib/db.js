// In-memory stand-in for a real database, so the example runs anywhere.
const sessions = new Map();
const projects = new Map();

export const db = {
  sessions: {
    async findById(id) {
      return sessions.get(id) ?? null;
    },
    async create(session) {
      sessions.set(session.id, session);
      return session;
    },
  },
  projects: {
    async findById(id) {
      return projects.get(id) ?? null;
    },
    async create(project) {
      projects.set(project.id, project);
      return project;
    },
    async delete(id) {
      projects.delete(id);
    },
  },
  reset() {
    sessions.clear();
    projects.clear();
  },
};
