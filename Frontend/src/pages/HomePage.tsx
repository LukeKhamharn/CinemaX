import ClientMenuBar from '../components/ClientMenuBar';

export default function HomePage() {
  return (
    <div className="home-page">
      <ClientMenuBar />
      <h1>Welcome to the Home Page!</h1>
      <p>This is the main landing page of our application.</p>
    </div>
  );
}