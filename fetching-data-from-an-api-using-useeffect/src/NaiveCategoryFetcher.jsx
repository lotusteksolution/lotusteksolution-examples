import { useEffect, useState } from 'react';

// The version most tutorials show. Kept only so the tests can prove it is broken.
export default function NaiveCategoryFetcher() {
  const [category, setCategory] = useState('posts');
  const [data, setData] = useState([]);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const response = await fetch(`https://jsonplaceholder.typicode.com/${category}`);
        const result = await response.json();
        setData(result);
      } catch (error) {
        console.error('Error fetching data:', error);
      }
    };

    fetchData();
  }, [category]);

  return (
    <div>
      <h2>Data for: {category}</h2>
      <button onClick={() => setCategory('users')}>Users</button>
      <button onClick={() => setCategory('comments')}>Comments</button>
      <ul>
        {data.slice(0, 5).map((item) => (
          <li key={item.id}>{item.title ?? item.name}</li>
        ))}
      </ul>
    </div>
  );
}
