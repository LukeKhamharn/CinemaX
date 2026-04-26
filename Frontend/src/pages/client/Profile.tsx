import { jwtDecode } from "jwt-decode";
import { useEffect, useState } from "react";
import toast, {Toaster} from "react-hot-toast";
import '../../styles/client/ProfilePage.css';
import ClientMenuBar from "../../components/client/ClientMenuBar";

type Client = {
    email: string;
    name: string;
    address: string;
    description: string;
    in_reward_description: boolean;
}
export default function ProfilePage() {
    // Config
    const token = localStorage.getItem('token');
    const email = jwtDecode<{ sub: string }>(localStorage.getItem('token') || '').sub;
    const url = import.meta.env.VITE_URL;
    
    // States
    const [client, setClient] = useState<Client | null>(null);
    const [editingDescription, setEditingDescription] = useState(false);
    const [newDescription, setNewDescription] = useState('');

    useEffect(() => {
        const response = fetch(`${url}/api/client/me?email=${email}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`,
            },
        })

        response.then(res => {
            if (res.ok) {
                res.json().then(data => setClient(data));
            } else {
                console.error('Failed to fetch client data.');
            }
        }).catch(error => {
            console.error('Failed to fetch client data.', error);
        });
    }, []);

    function handleDescriptionSave() {
        const response = fetch(`${url}/api/client/update-description`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`,
            },
            body: JSON.stringify({ email: email, description: newDescription })
        });

        response.then(res => {
            if (res.ok) {
                toast.success('Description updated successfully.');
                setEditingDescription(false);
                setClient(prev => prev ? { ...prev, description: newDescription } : prev); //Update only the description in the client state
            } else {
                toast.error('Failed to update description.');
            }
        }).catch(error => {
            console.error('Failed to update description.', error);
            toast.error('Failed to update description.');
        });
    }

    return (
        <div className="profile-container">
            <Toaster />
            <ClientMenuBar />
            <h1 style={{width:"fit-content"}}>Profile Page</h1>
            <hr />
            <div className="profile-item">
                <p className="profile-item-name">Name:</p>
                <p>{client?.name}</p>
            </div>
            <hr />
            <div className="profile-item">
                <p>Email:</p>
                <p>{client?.email}</p>
            </div>
            <hr />
            <div className="profile-item">
                <p>Address:</p>
                <p>{client?.address}</p>
            </div>
            <hr />
            <div className="profile-item">
                <div className="profile-label-edit">
                    <p>Description:</p>
                    <button onClick={() => {
                        setEditingDescription(!editingDescription);
                        setNewDescription(client?.description || '');
                    }}>Edit</button>
                </div>
                {editingDescription ? (
                    <div className="flex-vertical gap-1">
                        <textarea
                            className="profile-edit-description"
                            value={newDescription}
                            onChange={e => setNewDescription(e.target.value)}
                            placeholder="Enter new description"
                        />
                        <button onClick={handleDescriptionSave}>Save</button>
                    </div>
                ) : (
                    <p>{client === null || client.description === undefined || client.description === "" ? "No description provided." : client.description}</p>
                )}
            </div>
            <hr />
        </div>
    )
}