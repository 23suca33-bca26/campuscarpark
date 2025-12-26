import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './App.css';

const API_URL = 'http://localhost:8080/api';

function App() {
  const [vehicles, setVehicles] = useState([]);
  const [slots, setSlots] = useState([]);
  const [licensePlate, setLicensePlate] = useState('');
  const [ownerName, setOwnerName] = useState('');
  const [loading, setLoading] = useState(false);

  // Fetch vehicles and slots on component mount
  useEffect(() => {
    fetchVehicles();
    fetchSlots();
  }, []);

  const fetchVehicles = async () => {
    try {
      const response = await axios.get(`${API_URL}/vehicles`);
      setVehicles(Array.isArray(response.data) ? response.data : [response.data]);
    } catch (error) {
      console.error('Error fetching vehicles:', error);
    }
  };

  const fetchSlots = async () => {
    try {
      const response = await axios.get(`${API_URL}/parking-slots`);
      setSlots(Array.isArray(response.data) ? response.data : []);
    } catch (error) {
      console.error('Error fetching slots:', error);
    }
  };

  const getErrorMessage = (error) => {
    // Try to extract error message from various response formats
    if (error.response?.data) {
      // If data is a string, return it directly
      if (typeof error.response.data === 'string') {
        return error.response.data;
      }
      // If data is an object with message property
      if (error.response.data.message) {
        return error.response.data.message;
      }
      // If data is an object, convert to string
      return JSON.stringify(error.response.data);
    }
    // Fallback to error message
    return error.message || 'Unknown error occurred';
  };

  const registerVehicle = async (e) => {
    e.preventDefault();
    
    // Frontend validation
    const trimmedPlate = licensePlate.trim();
    const trimmedName = ownerName.trim();
    
    if (!trimmedPlate) {
      alert('Please enter a license plate');
      return;
    }
    
    if (!trimmedName) {
      alert('Please enter the owner name');
      return;
    }

    setLoading(true);
    try {
      console.log('Registering vehicle:', { licensePlate: trimmedPlate, ownerName: trimmedName });
      const response = await axios.post(`${API_URL}/vehicles/register`, {
        licensePlate: trimmedPlate,
        ownerName: trimmedName
      });
      console.log('Registration successful:', response.data);
      setLicensePlate('');
      setOwnerName('');
      alert('Vehicle registered successfully!');
      fetchVehicles();
    } catch (error) {
      console.error('Full error response:', error);
      const errorMessage = getErrorMessage(error);
      console.error('Extracted error message:', errorMessage);
      alert('Error registering vehicle: ' + errorMessage);
    } finally {
      setLoading(false);
    }
  };

  const allocateSlot = async (vehicleId) => {
    setLoading(true);
    try {
      console.log('Allocating slot for vehicle:', vehicleId);
      const response = await axios.post(`${API_URL}/parking-slots/allocate`, { vehicleId });
      console.log('Allocation successful:', response.data);
      alert('Parking slot allocated successfully!');
      fetchSlots();
      fetchVehicles();
    } catch (error) {
      console.error('Full error response:', error);
      const errorMessage = getErrorMessage(error);
      alert('Error allocating slot: ' + errorMessage);
    } finally {
      setLoading(false);
    }
  };

  const releaseSlot = async (vehicleId) => {
    setLoading(true);
    try {
      console.log('Releasing slot for vehicle:', vehicleId);
      const response = await axios.post(`${API_URL}/parking-slots/release`, { vehicleId });
      console.log('Release successful:', response.data);
      alert('Parking slot released successfully!');
      fetchSlots();
      fetchVehicles();
    } catch (error) {
      console.error('Full error response:', error);
      const errorMessage = getErrorMessage(error);
      alert('Error releasing slot: ' + errorMessage);
    } finally {
      setLoading(false);
    }
  };

  const deleteVehicle = async (vehicleId) => {
    if (!window.confirm('Are you sure you want to delete this vehicle?')) {
      return;
    }

    setLoading(true);
    try {
      console.log('Deleting vehicle:', vehicleId);
      const response = await axios.delete(`${API_URL}/vehicles/${vehicleId}`);
      console.log('Delete successful:', response.data);
      alert('Vehicle deleted successfully!');
      fetchVehicles();
    } catch (error) {
      console.error('Full error response:', error);
      const errorMessage = getErrorMessage(error);
      alert('Error deleting vehicle: ' + errorMessage);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container">
      <header className="header">
        <h1>🚗 Car Park Management System</h1>
        <p>Manage your parking efficiently</p>
      </header>

      <div className="content">
        {/* Register Vehicle Section */}
        <section className="card">
          <h2>Register New Vehicle</h2>
          <form onSubmit={registerVehicle}>
            <div className="form-group">
              <input
                type="text"
                placeholder="License Plate (e.g., XYZ789)"
                value={licensePlate}
                onChange={(e) => setLicensePlate(e.target.value)}
                disabled={loading}
              />
            </div>
            <div className="form-group">
              <input
                type="text"
                placeholder="Owner Name"
                value={ownerName}
                onChange={(e) => setOwnerName(e.target.value)}
                disabled={loading}
              />
            </div>
            <button type="submit" disabled={loading}>
              {loading ? 'Registering...' : 'Register Vehicle'}
            </button>
          </form>
        </section>

        {/* Vehicles Section */}
        <section className="card">
          <h2>Registered Vehicles ({vehicles.length})</h2>
          {vehicles.length === 0 ? (
            <p className="empty-state">No vehicles registered yet</p>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>License Plate</th>
                  <th>Owner</th>
                  <th>Registered</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {vehicles.map((vehicle) => (
                  <tr key={vehicle.id}>
                    <td className="plate">{vehicle.licensePlate}</td>
                    <td>{vehicle.ownerName}</td>
                    <td>{new Date(vehicle.createdAt).toLocaleDateString()}</td>
                    <td className="actions">
                      {!vehicle.isAllocated ? (
                        <>
                          <button 
                            className="btn-allocate"
                            onClick={() => allocateSlot(vehicle.id)}
                            disabled={loading}
                          >
                            Allocate
                          </button>
                          <button 
                            className="btn-delete"
                            onClick={() => deleteVehicle(vehicle.id)}
                            disabled={loading}
                          >
                            Delete
                          </button>
                        </>
                      ) : (
                        <button 
                          className="btn-release"
                          onClick={() => releaseSlot(vehicle.id)}
                          disabled={loading}
                        >
                          Release
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </section>

        {/* Parking Slots Section */}
        <section className="card">
          <h2>Parking Slots Status</h2>
          <div className="slots-grid">
            {slots.length === 0 ? (
              <p className="empty-state">No parking slots found</p>
            ) : (
              slots.map((slot) => (
                <div 
                  key={slot.id} 
                  className={`slot ${slot.available ? 'available' : 'occupied'}`}
                >
                  <span className="slot-number">{slot.slotNumber}</span>
                  <span className="slot-status">
                    {slot.available ? '✓ Available' : '✗ Occupied'}
                  </span>
                </div>
              ))
            )}
          </div>
        </section>
      </div>

      <footer className="footer">
        <p>Backend: Spring Boot | Frontend: React | Database: H2</p>
      </footer>
    </div>
  );
}

export default App;
