import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate, Navigate } from 'react-router-dom';
import { 
  Container, Navbar, Nav, Card, Table, Button, Form, 
  Modal, Alert, Spinner, InputGroup, Badge 
} from 'react-bootstrap';
import { documentAPI, searchAPI, accessRequestAPI } from '../services/api';

const Dashboard = () => {
  const { user, logout, isAdmin, loading } = useAuth();
  const navigate = useNavigate();
  const [documents, setDocuments] = useState([]);
  const [searchResults, setSearchResults] = useState([]);
  const [searchQuery, setSearchQuery] = useState('');
  const [isLoadingDocuments, setIsLoadingDocuments] = useState(false);
  const [showUploadModal, setShowUploadModal] = useState(false);
  const [file, setFile] = useState(null);
  const [keywords, setKeywords] = useState('');
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [pendingRequests, setPendingRequests] = useState([]);
  const [myRequests, setMyRequests] = useState([]);
  const [loadingRequests, setLoadingRequests] = useState(false);

  useEffect(() => {
    loadDocuments();
    loadPendingRequests();
    loadMyRequests();
  }, []);

  const loadDocuments = async () => {
    setIsLoadingDocuments(true);
    try {
      const response = await documentAPI.getAll();
      setDocuments(response.data);
    } catch (err) {
      setError('Failed to load documents');
    }
    setIsLoadingDocuments(false);
  };

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!searchQuery.trim()) {
      setSearchResults([]);
      return;
    }

    setIsLoadingDocuments(true);
    try {
      const response = await searchAPI.search(searchQuery);
      setSearchResults(response.data);
      setMessage(`Found ${response.data.length} document(s)`);
    } catch (err) {
      setError('Search failed: ' + (err.response?.data || err.message));
    }
    setIsLoadingDocuments(false);
  };

  const handleFileUpload = async (e) => {
    e.preventDefault();
    if (!file) {
      setError('Please select a file');
      return;
    }

    setUploading(true);
    setError('');
    try {
      await documentAPI.upload(file, keywords);
      setMessage('File uploaded successfully');
      setShowUploadModal(false);
      setFile(null);
      setKeywords('');
      loadDocuments();
    } catch (err) {
      setError('Upload failed: ' + (err.response?.data || err.message));
    }
    setUploading(false);
  };

  const handleDownload = async (id, filename) => {
    try {
      const response = await documentAPI.download(id);
      // response.data is already a Blob when responseType is 'blob'
      const blob = response.data instanceof Blob ? response.data : new Blob([response.data]);
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', filename);
      document.body.appendChild(link);
      link.click();
      // Clean up
      window.URL.revokeObjectURL(url);
      link.remove();
      setMessage('File downloaded successfully');
    } catch (err) {
      console.error('Download error:', err);
      // Handle 403 Forbidden - access request sent
      if (err.response?.status === 403) {
        // Try to get error message from blob response
        if (err.response?.data instanceof Blob) {
          err.response.data.text().then(text => {
            setMessage(text || 'Access request has been sent to the document owner. Please wait for approval.');
          });
        } else {
          const errorMsg = err.response?.data || 'Access request has been sent to the document owner. Please wait for approval.';
          setMessage(errorMsg);
        }
      } else {
        // Other errors
        if (err.response?.data instanceof Blob) {
          err.response.data.text().then(text => {
            setError('Download failed: ' + text);
          });
        } else {
          setError('Download failed: ' + (err.response?.data?.message || err.response?.data || err.message));
        }
      }
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this document?')) {
      return;
    }

    try {
      await documentAPI.delete(id);
      setMessage('Document deleted successfully');
      loadDocuments();
      if (searchResults.length > 0) {
        setSearchResults(searchResults.filter(doc => doc.id !== id));
      }
    } catch (err) {
      setError('Delete failed: ' + (err.response?.data || err.message));
    }
  };

  const loadPendingRequests = async () => {
    setLoadingRequests(true);
    try {
      const response = await accessRequestAPI.getPending();
      setPendingRequests(response.data);
    } catch (err) {
      console.error('Failed to load pending requests:', err);
    }
    setLoadingRequests(false);
  };

  const loadMyRequests = async () => {
    try {
      const response = await accessRequestAPI.getMyRequests();
      setMyRequests(response.data);
    } catch (err) {
      console.error('Failed to load my requests:', err);
    }
  };

  const handleApprove = async (requestId) => {
    try {
      await accessRequestAPI.approve(requestId);
      setMessage('Access request approved successfully');
      loadPendingRequests();
      loadMyRequests();
    } catch (err) {
      setError('Failed to approve request: ' + (err.response?.data || err.message));
    }
  };

  const handleReject = async (requestId) => {
    try {
      await accessRequestAPI.reject(requestId);
      setMessage('Access request rejected');
      loadPendingRequests();
      loadMyRequests();
    } catch (err) {
      setError('Failed to reject request: ' + (err.response?.data || err.message));
    }
  };

  const formatFileSize = (bytes) => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
  };

  const displayDocuments = searchResults.length > 0 ? searchResults : documents;

  // Redirect admins to admin dashboard
  if (!loading && isAdmin) {
    return <Navigate to="/admin" replace />;
  }

  return (
    <>
      <Navbar bg="dark" variant="dark" expand="lg">
        <Container>
          <Navbar.Brand>Cloud Encryption System</Navbar.Brand>
          <Navbar.Toggle aria-controls="basic-navbar-nav" />
          <Navbar.Collapse id="basic-navbar-nav">
            <Nav className="me-auto">
              <Nav.Link onClick={() => navigate('/dashboard')}>Dashboard</Nav.Link>
              {isAdmin && (
                <Nav.Link onClick={() => navigate('/admin')}>Admin Panel</Nav.Link>
              )}
            </Nav>
            <Nav>
              <Navbar.Text className="me-3">Welcome, {user?.username}</Navbar.Text>
              <Nav.Link onClick={logout}>Logout</Nav.Link>
            </Nav>
          </Navbar.Collapse>
        </Container>
      </Navbar>

      <Container className="mt-4">
        {error && <Alert variant="danger" onClose={() => setError('')} dismissible>{error}</Alert>}
        {message && <Alert variant="success" onClose={() => setMessage('')} dismissible>{message}</Alert>}

        <Card className="mb-4">
          <Card.Header>
            <h4>Fuzzy Keyword Search</h4>
          </Card.Header>
          <Card.Body>
            <Form onSubmit={handleSearch}>
              <InputGroup>
                <Form.Control
                  type="text"
                  placeholder="Enter keywords to search..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                />
                <Button variant="primary" type="submit" disabled={isLoadingDocuments}>
                  {isLoadingDocuments ? <Spinner size="sm" /> : 'Search'}
                </Button>
                {searchResults.length > 0 && (
                  <Button variant="secondary" onClick={() => { setSearchResults([]); setSearchQuery(''); loadDocuments(); }}>
                    Clear
                  </Button>
                )}
              </InputGroup>
            </Form>
          </Card.Body>
        </Card>

        <Card>
          <Card.Header className="d-flex justify-content-between align-items-center">
            <h4>My Documents</h4>
            <Button variant="primary" onClick={() => setShowUploadModal(true)}>
              Upload Document
            </Button>
          </Card.Header>
          <Card.Body>
            {isLoadingDocuments && documents.length === 0 ? (
              <div className="text-center">
                <Spinner animation="border" />
              </div>
            ) : displayDocuments.length === 0 ? (
              <p className="text-center text-muted">No documents found</p>
            ) : (
              <Table striped bordered hover>
                <thead>
                  <tr>
                    <th>File Name</th>
                    <th>Keywords</th>
                    {searchResults.length > 0 && <th>Owner</th>}
                    <th>Size</th>
                    <th>Uploaded</th>
                    {searchResults.length > 0 && <th>Relevance</th>}
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {displayDocuments.map((doc) => {
                    const isOwner = doc.userId === user?.userId;
                    return (
                    <tr key={doc.id}>
                      <td>{doc.fileName}</td>
                      <td>
                        {doc.manualKeywords ? (
                          <Badge bg="info" className="me-1">
                            {doc.manualKeywords.split(',').slice(0, 3).map((kw, i) => (
                              <span key={i}>{kw.trim()}{i < Math.min(2, doc.manualKeywords.split(',').length - 1) && ', '}</span>
                            ))}
                            {doc.manualKeywords.split(',').length > 3 && '...'}
                          </Badge>
                        ) : (
                          <span className="text-muted">No keywords</span>
                        )}
                      </td>
                      {searchResults.length > 0 && (
                        <td>
                          <Badge bg={isOwner ? "primary" : "secondary"}>
                            {doc.username}
                          </Badge>
                        </td>
                      )}
                      <td>{formatFileSize(doc.fileSize)}</td>
                      <td>{new Date(doc.uploadedAt).toLocaleDateString()}</td>
                      {searchResults.length > 0 && (
                        <td>
                          {doc.relevanceScore ? (
                            <Badge bg="success">{doc.relevanceScore.toFixed(2)}</Badge>
                          ) : (
                            <Badge bg="secondary">N/A</Badge>
                          )}
                        </td>
                      )}
                      <td>
                        {isOwner ? (
                          <>
                            <Button
                              variant="success"
                              size="sm"
                              className="me-2"
                              onClick={() => handleDownload(doc.id, doc.fileName)}
                            >
                              Download
                            </Button>
                            <Button
                              variant="danger"
                              size="sm"
                              onClick={() => handleDelete(doc.id)}
                            >
                              Delete
                            </Button>
                          </>
                        ) : (
                          <Button
                            variant="warning"
                            size="sm"
                            onClick={() => handleDownload(doc.id, doc.fileName)}
                          >
                            Request Access & Download
                          </Button>
                        )}
                      </td>
                    </tr>
                  )})}
                </tbody>
              </Table>
            )}
          </Card.Body>
        </Card>

        {/* Pending Access Requests - For Document Owners */}
        <Card className="mb-4">
          <Card.Header>
            <h4>Pending Access Requests</h4>
            <small className="text-muted">Users requesting access to your documents</small>
          </Card.Header>
          <Card.Body>
            {loadingRequests ? (
              <div className="text-center">
                <Spinner animation="border" />
              </div>
            ) : pendingRequests.length === 0 ? (
              <p className="text-center text-muted">No pending access requests</p>
            ) : (
              <Table striped bordered hover>
                <thead>
                  <tr>
                    <th>Document</th>
                    <th>Requested By</th>
                    <th>Requested At</th>
                    <th>Message</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {pendingRequests.map((request) => (
                    <tr key={request.id}>
                      <td>
                        <strong>{request.documentName}</strong>
                      </td>
                      <td>
                        <Badge bg="info">{request.requesterUsername}</Badge>
                      </td>
                      <td>
                        {request.requestedAt ? new Date(request.requestedAt).toLocaleString() : 'N/A'}
                      </td>
                      <td>
                        <small className="text-muted">
                          {request.message || 'No message'}
                        </small>
                      </td>
                      <td>
                        <Button
                          variant="success"
                          size="sm"
                          className="me-2"
                          onClick={() => handleApprove(request.id)}
                        >
                          Approve
                        </Button>
                        <Button
                          variant="danger"
                          size="sm"
                          onClick={() => handleReject(request.id)}
                        >
                          Reject
                        </Button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </Table>
            )}
          </Card.Body>
        </Card>

        {/* My Access Requests - For Requesters */}
        <Card className="mb-4">
          <Card.Header>
            <h4>My Access Requests</h4>
            <small className="text-muted">Requests I sent to access documents</small>
          </Card.Header>
          <Card.Body>
            {myRequests.length === 0 ? (
              <p className="text-center text-muted">No access requests sent</p>
            ) : (
              <Table striped bordered hover>
                <thead>
                  <tr>
                    <th>Document</th>
                    <th>Owner</th>
                    <th>Status</th>
                    <th>Requested At</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {myRequests.map((request) => (
                    <tr key={request.id}>
                      <td>
                        <strong>{request.documentName}</strong>
                      </td>
                      <td>
                        <Badge bg="secondary">{request.ownerUsername}</Badge>
                      </td>
                      <td>
                        <Badge bg={
                          request.status === 'APPROVED' ? 'success' :
                          request.status === 'REJECTED' ? 'danger' :
                          'warning'
                        }>
                          {request.status}
                        </Badge>
                      </td>
                      <td>
                        {request.requestedAt ? new Date(request.requestedAt).toLocaleString() : 'N/A'}
                      </td>
                      <td>
                        {request.status === 'APPROVED' ? (
                          <Button
                            variant="success"
                            size="sm"
                            onClick={() => handleDownload(request.documentId, request.documentName)}
                          >
                            Download
                          </Button>
                        ) : request.status === 'PENDING' ? (
                          <small className="text-muted">Waiting for approval...</small>
                        ) : (
                          <small className="text-muted">Access denied</small>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </Table>
            )}
          </Card.Body>
        </Card>
      </Container>

      <Modal show={showUploadModal} onHide={() => setShowUploadModal(false)}>
        <Modal.Header closeButton>
          <Modal.Title>Upload Document</Modal.Title>
        </Modal.Header>
        <Form onSubmit={handleFileUpload}>
          <Modal.Body>
            {error && <Alert variant="danger">{error}</Alert>}
            <Form.Group className="mb-3">
              <Form.Label>Select File</Form.Label>
              <Form.Control
                type="file"
                onChange={(e) => setFile(e.target.files[0])}
                required
              />
            </Form.Group>
            <Form.Group className="mb-3">
              <Form.Label>Keywords (Optional)</Form.Label>
              <Form.Control
                type="text"
                placeholder="Enter keywords separated by commas (e.g., project, report, 2024)"
                value={keywords}
                onChange={(e) => setKeywords(e.target.value)}
              />
              <Form.Text className="text-muted">
                Add keywords to help search your documents. Separate multiple keywords with commas.
              </Form.Text>
            </Form.Group>
            <Alert variant="info">
              Files will be encrypted using chaos-based encryption before upload. Search uses keywords instead of filename.
            </Alert>
          </Modal.Body>
          <Modal.Footer>
            <Button variant="secondary" onClick={() => setShowUploadModal(false)}>
              Cancel
            </Button>
            <Button variant="primary" type="submit" disabled={uploading}>
              {uploading ? 'Uploading...' : 'Upload'}
            </Button>
          </Modal.Footer>
        </Form>
      </Modal>
    </>
  );
};

export default Dashboard;
