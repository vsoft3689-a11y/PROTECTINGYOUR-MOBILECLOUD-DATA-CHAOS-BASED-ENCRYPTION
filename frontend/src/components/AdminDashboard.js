import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import { 
  Container, Navbar, Nav, Card, Table, Button, 
  Row, Col, Spinner, Alert, Badge 
} from 'react-bootstrap';
import { adminAPI } from '../services/api';

const AdminDashboard = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [users, setUsers] = useState([]);
  const [documents, setDocuments] = useState([]);
  const [topKeywords, setTopKeywords] = useState([]);
  const [statistics, setStatistics] = useState(null);
  const [loading, setLoading] = useState(false);
  const [activeTab, setActiveTab] = useState('statistics');
  const [error, setError] = useState('');

  useEffect(() => {
    loadStatistics();
  }, []);

  useEffect(() => {
    if (activeTab === 'users') {
      loadUsers();
    } else if (activeTab === 'documents') {
      loadDocuments();
    } else if (activeTab === 'keywords') {
      loadTopKeywords();
    }
  }, [activeTab]);

  const loadStatistics = async () => {
    setLoading(true);
    setError('');
    try {
      const response = await adminAPI.getStatistics();
      setStatistics(response.data);
    } catch (err) {
      console.error('Statistics error:', err);
      const errorMessage = err.response?.data?.message || err.response?.data || err.message || 'Failed to load statistics';
      setError(`Failed to load statistics: ${errorMessage}`);
    } finally {
      setLoading(false);
    }
  };

  const loadUsers = async () => {
    setLoading(true);
    try {
      const response = await adminAPI.getUsers();
      setUsers(response.data);
    } catch (err) {
      setError('Failed to load users');
    }
    setLoading(false);
  };

  const loadDocuments = async () => {
    setLoading(true);
    try {
      const response = await adminAPI.getDocuments();
      setDocuments(response.data);
    } catch (err) {
      setError('Failed to load documents');
    }
    setLoading(false);
  };

  const loadTopKeywords = async () => {
    setLoading(true);
    try {
      const response = await adminAPI.getTopKeywords(20);
      setTopKeywords(response.data);
    } catch (err) {
      setError('Failed to load keywords');
    }
    setLoading(false);
  };

  const formatFileSize = (bytes) => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
  };

  return (
    <>
      <Navbar bg="dark" variant="dark" expand="lg">
        <Container>
          <Navbar.Brand>Admin Dashboard</Navbar.Brand>
          <Navbar.Toggle aria-controls="basic-navbar-nav" />
          <Navbar.Collapse id="basic-navbar-nav">
            <Nav className="me-auto">
              <Nav.Link onClick={() => navigate('/admin')}>Admin Panel</Nav.Link>
            </Nav>
            <Nav>
              <Navbar.Text className="me-3">Admin: {user?.username}</Navbar.Text>
              <Nav.Link onClick={logout}>Logout</Nav.Link>
            </Nav>
          </Navbar.Collapse>
        </Container>
      </Navbar>

      <Container className="mt-4">
        {error && (
          <Alert variant="danger" onClose={() => setError('')} dismissible>
            <strong>Error:</strong> {error}
            <br />
            <small>Check browser console (F12) for more details</small>
          </Alert>
        )}

        <Card className="mb-4">
          <Card.Header>
            <Nav variant="tabs" defaultActiveKey="statistics">
              <Nav.Item>
                <Nav.Link eventKey="statistics" onClick={() => setActiveTab('statistics')}>
                  Statistics
                </Nav.Link>
              </Nav.Item>
              <Nav.Item>
                <Nav.Link eventKey="users" onClick={() => setActiveTab('users')}>
                  Users
                </Nav.Link>
              </Nav.Item>
              <Nav.Item>
                <Nav.Link eventKey="documents" onClick={() => setActiveTab('documents')}>
                  Documents
                </Nav.Link>
              </Nav.Item>
              <Nav.Item>
                <Nav.Link eventKey="keywords" onClick={() => setActiveTab('keywords')}>
                  Top Keywords
                </Nav.Link>
              </Nav.Item>
            </Nav>
          </Card.Header>
          <Card.Body>
            {loading ? (
              <div className="text-center">
                <Spinner animation="border" />
              </div>
            ) : (
              <>
                {activeTab === 'statistics' && !loading && !statistics && !error && (
                  <div className="text-center text-muted">
                    <p>No statistics available</p>
                  </div>
                )}
                {activeTab === 'statistics' && statistics && (
                  <Row>
                    <Col md={3}>
                      <Card className="text-center mb-3">
                        <Card.Body>
                          <h5>Total Users</h5>
                          <h2>{statistics.totalUsers}</h2>
                        </Card.Body>
                      </Card>
                    </Col>
                    <Col md={3}>
                      <Card className="text-center mb-3">
                        <Card.Body>
                          <h5>Total Documents</h5>
                          <h2>{statistics.totalDocuments}</h2>
                        </Card.Body>
                      </Card>
                    </Col>
                    <Col md={3}>
                      <Card className="text-center mb-3">
                        <Card.Body>
                          <h5>Total Keywords</h5>
                          <h2>{statistics.totalKeywords}</h2>
                        </Card.Body>
                      </Card>
                    </Col>
                    <Col md={3}>
                      <Card className="text-center mb-3">
                        <Card.Body>
                          <h5>Total Searches</h5>
                          <h2>{statistics.totalSearches}</h2>
                        </Card.Body>
                      </Card>
                    </Col>
                    <Col md={12}>
                      <Card className="text-center">
                        <Card.Body>
                          <h5>Average Response Time</h5>
                          <h2>{statistics.averageResponseTime?.toFixed(2)} ms</h2>
                        </Card.Body>
                      </Card>
                    </Col>
                  </Row>
                )}

                {activeTab === 'users' && (
                  <Table striped bordered hover>
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Username</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Created</th>
                        <th>Failed Logins</th>
                      </tr>
                    </thead>
                    <tbody>
                      {users.map((u) => (
                        <tr key={u.id}>
                          <td>{u.id}</td>
                          <td>{u.username}</td>
                          <td>{u.email}</td>
                          <td>
                            <Badge bg={u.role === 'ADMIN' ? 'danger' : 'primary'}>
                              {u.role}
                            </Badge>
                          </td>
                          <td>{new Date(u.createdAt).toLocaleDateString()}</td>
                          <td>{u.failedLoginAttempts || 0}</td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                )}

                {activeTab === 'documents' && (
                  <Table striped bordered hover>
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>File Name</th>
                        <th>Size</th>
                        <th>User</th>
                        <th>Uploaded</th>
                      </tr>
                    </thead>
                    <tbody>
                      {documents.map((doc) => (
                        <tr key={doc.id}>
                          <td>{doc.id}</td>
                          <td>{doc.fileName}</td>
                          <td>{formatFileSize(doc.fileSize)}</td>
                          <td>{doc.username}</td>
                          <td>{new Date(doc.uploadedAt).toLocaleDateString()}</td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                )}

                {activeTab === 'keywords' && (
                  <Table striped bordered hover>
                    <thead>
                      <tr>
                        <th>Keyword</th>
                        <th>Search Count</th>
                      </tr>
                    </thead>
                    <tbody>
                      {topKeywords.map((kw, index) => (
                        <tr key={index}>
                          <td>{kw.word}</td>
                          <td>
                            <Badge bg="info">{kw.searchCount}</Badge>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                )}
              </>
            )}
          </Card.Body>
        </Card>
      </Container>
    </>
  );
};

export default AdminDashboard;
