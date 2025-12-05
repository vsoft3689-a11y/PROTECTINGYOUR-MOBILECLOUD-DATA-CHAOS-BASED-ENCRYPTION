import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Login from './components/Login';
import Register from './components/Register';
import Dashboard from './components/Dashboard';
import AdminDashboard from './components/AdminDashboard';

const PrivateRoute = ({ children }) => {
  const { isAuthenticated, loading } = useAuth();
  
  if (loading) {
    return <div className="text-center mt-5">Loading...</div>;
  }
  
  return isAuthenticated ? children : <Navigate to="/login" />;
};

const AdminRoute = ({ children }) => {
  const { isAuthenticated, isAdmin, loading } = useAuth();
  
  if (loading) {
    return <div className="text-center mt-5">Loading...</div>;
  }
  
  if (!isAuthenticated) {
    return <Navigate to="/login" />;
  }
  
  if (!isAdmin) {
    return <Navigate to="/dashboard" />;
  }
  
  return children;
};

function AppRoutes() {
  const { isAuthenticated, isAdmin, loading } = useAuth();

  // Redirect component that routes based on role
  const RoleBasedRedirect = () => {
    if (loading) {
      return <div className="text-center mt-5">Loading...</div>;
    }
    if (isAuthenticated) {
      return isAdmin ? <Navigate to="/admin" /> : <Navigate to="/dashboard" />;
    }
    return <Navigate to="/login" />;
  };

  return (
    <Routes>
      <Route 
        path="/login" 
        element={isAuthenticated ? <RoleBasedRedirect /> : <Login />} 
      />
      <Route 
        path="/register" 
        element={isAuthenticated ? <RoleBasedRedirect /> : <Register />} 
      />
      <Route 
        path="/dashboard" 
        element={
          <PrivateRoute>
            {isAdmin ? <Navigate to="/admin" /> : <Dashboard />}
          </PrivateRoute>
        } 
      />
      <Route 
        path="/admin" 
        element={
          <AdminRoute>
            <AdminDashboard />
          </AdminRoute>
        } 
      />
      <Route path="/" element={<RoleBasedRedirect />} />
    </Routes>
  );
}

function App() {
  return (
    <Router>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </Router>
  );
}

export default App;
