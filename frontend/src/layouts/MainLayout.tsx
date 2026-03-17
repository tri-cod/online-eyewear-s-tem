import { Outlet } from 'react-router-dom';
import Footer from '../components/common/Footer';
import Header from '../components/common/Header';

export default function MainLayout() {
  return (
    <>
      <Header />
      <main className="container" style={{ padding: '20px 0' }}>
        <Outlet />
      </main>
      <Footer />
    </>
  );
}
