import { BrowserRouter, Navigate, Outlet, Route, Routes } from "react-router-dom";
import "./App.css";
import HomePage from "./pages/HomePage";
import ClientRegistrationPage from "./pages/client/Registration";
import LoginPage from "./pages/client/Login";
import ClientDashboardPage from "./pages/client/Dashboard";
import PaymentMethodsPage from "./pages/client/PaymentMethods";
import BrowsePage from "./pages/client/Browse";
import MovieScreeningPage from "./pages/client/MovieScreenings";
import RequireClient from "./components/client/RequireClient";
import RequireAdmin from "./components/admin/RequireAdmin";
import AdminLoginPage from "./pages/admin/Login";
import AdminDashboardPage from "./pages/admin/Dashboard";
import AddScreeningPage from "./pages/admin/AddScreening";
import ViewScreeningPage from "./pages/admin/ViewScreening";
import ProfilePage from "./pages/client/Profile";
import AnalyticsPage from "./pages/admin/Analytics";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/register" element={<ClientRegistrationPage />} />
        <Route path="/login" element={<LoginPage />} />

        <Route
          path="/client"
          element={
            <RequireClient>
              <Outlet />
            </RequireClient>
          }
        >
          <Route path="dashboard" element={<ClientDashboardPage />} />
          <Route path="browse" element={<BrowsePage />} />
          <Route path="book/:movieId" element={<MovieScreeningPage />} />
          <Route path="payment-methods" element={<PaymentMethodsPage />} />
          <Route path="profile" element={<ProfilePage />} />
          <Route path="*" element={<Navigate to="/client/dashboard" replace />} />
        </Route>

        <Route path="/admin/login" element={<AdminLoginPage />} />

        <Route
          path="/admin"
          element={
            <RequireAdmin>
              <Outlet />
            </RequireAdmin>
          }
        >
          <Route index element={<AdminDashboardPage />} />
          <Route path="dashboard" element={<AdminDashboardPage />} />
          <Route path="add-screening" element={<AddScreeningPage />} />
          <Route path="view-screenings" element={<ViewScreeningPage />} />
          <Route path="analytics" element={<AnalyticsPage />} />
          <Route path="*" element={<Navigate to="/admin/dashboard" replace />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;