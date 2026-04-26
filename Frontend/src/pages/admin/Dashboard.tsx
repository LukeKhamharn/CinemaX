import AdminMenuBar from "../../components/admin/AdminMenuBar";

export default function AdminDashboardPage() {
    return (
        <div className="flex-vertical full-width-height margin-horizontal-1">
            <AdminMenuBar />
            <h1>Admin Dashboard</h1>
            <p>Welcome to the admin dashboard!</p>
        </div>
    );
}