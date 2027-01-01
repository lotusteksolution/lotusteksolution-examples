import ProfileCard from './ProfileCard.jsx';
import { useSavedTheme, useUser, useWindowWidth } from './hooks.js';

export default function UserProfileWithHooks({ userId }) {
  const { user, error } = useUser(userId);
  const width = useWindowWidth();
  const [theme, toggleTheme] = useSavedTheme();

  return (
    <ProfileCard
      user={user}
      error={error}
      layout={width < 768 ? 'compact' : 'wide'}
      width={width}
      theme={theme}
      onToggleTheme={toggleTheme}
    />
  );
}
