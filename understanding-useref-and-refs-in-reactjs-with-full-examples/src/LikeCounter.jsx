import { useState } from 'react';
import { Button } from 'react-bootstrap';

export function LikeCounter() {
  const [likes, setLikes] = useState(0);

  return (
    <>
      <p>Likes: {likes}</p>
      <Button onClick={() => setLikes(likes + 1)}>Like</Button>
    </>
  );
}
