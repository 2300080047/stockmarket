import { useEffect, useRef, useState } from 'react';
import Navbar from '../components/Navbar';
import { useAuth } from '../context/AuthContext';
import { getImageUrl, profileApi } from '../services/api';

export default function Profile() {
  const { user, updateUser } = useAuth();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [changingPassword, setChangingPassword] = useState(false);
  const [uploadingPic, setUploadingPic] = useState(false);

  const fileInputRef = useRef(null);

  useEffect(() => {
    profileApi.getProfile()
      .then((res) => setProfile(res.data))
      .catch((err) => setError(err.response?.data?.message || 'Failed to load profile'))
      .finally(() => setLoading(false));
  }, []);

  const handleChangePassword = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    if (newPassword !== confirmPassword) {
      setError('New passwords do not match');
      return;
    }

    setChangingPassword(true);
    try {
      const { data } = await profileApi.changePassword(currentPassword, newPassword);
      setSuccess(data.message);
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to change password');
    } finally {
      setChangingPassword(false);
    }
  };

  const handlePicUpload = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    setUploadingPic(true);
    setError('');
    setSuccess('');
    try {
      const { data } = await profileApi.uploadPicture(file);
      setProfile(data);
      updateUser({
        profilePic: data.profilePic,
        fullName: data.fullName,
        firstName: data.firstName,
        lastName: data.lastName,
      });
      setSuccess('Profile picture updated');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to upload picture');
    } finally {
      setUploadingPic(false);
    }
  };

  const displayProfile = profile || user;
  const picUrl = getImageUrl(displayProfile?.profilePic);

  return (
    <div className="app-shell">
      <Navbar />
      <div className="main-content">
        <div className="container" style={{ maxWidth: '720px' }}>
          <h2 className="page-title">My Profile</h2>
          <p className="page-subtitle">Manage your account settings</p>

          {loading ? (
            <div className="text-center text-muted py-5">Loading profile...</div>
          ) : (
            <>
              {error && <div className="alert alert-danger">{error}</div>}
              {success && <div className="alert alert-success">{success}</div>}

              <div className="profile-card mb-4">
                <div className="profile-header">
                  <div className="profile-avatar-wrapper">
                    {picUrl ? (
                      <img src={picUrl} alt="Profile" className="profile-avatar-large" />
                    ) : (
                      <div className="profile-avatar-large profile-avatar-placeholder">
                        {(displayProfile?.fullName || displayProfile?.username || '?').charAt(0).toUpperCase()}
                      </div>
                    )}
                    <button
                      className="profile-avatar-edit"
                      onClick={() => fileInputRef.current?.click()}
                      disabled={uploadingPic}
                      title="Change photo"
                    >
                      {uploadingPic ? '...' : '📷'}
                    </button>
                    <input
                      ref={fileInputRef}
                      type="file"
                      accept="image/*"
                      className="d-none"
                      onChange={handlePicUpload}
                    />
                  </div>
                  <div>
                    <h3 className="profile-name">{displayProfile?.fullName || displayProfile?.username}</h3>
                    <p className="profile-email text-muted mb-1">@{displayProfile?.username}</p>
                    <p className="profile-email text-muted mb-0">{displayProfile?.email}</p>
                    <span className="badge bg-secondary mt-2">
                      {displayProfile?.role === 'ROLE_ADMIN' ? 'Admin' : 'User'}
                    </span>
                  </div>
                </div>
              </div>

              <div className="profile-card">
                <h5 className="profile-section-title">Change Password</h5>
                <form onSubmit={handleChangePassword}>
                  <div className="mb-3">
                    <label className="form-label">Current Password</label>
                    <input
                      type="password"
                      className="form-control"
                      value={currentPassword}
                      onChange={(e) => setCurrentPassword(e.target.value)}
                      required
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">New Password</label>
                    <input
                      type="password"
                      className="form-control"
                      value={newPassword}
                      onChange={(e) => setNewPassword(e.target.value)}
                      required
                      minLength={6}
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Confirm New Password</label>
                    <input
                      type="password"
                      className="form-control"
                      value={confirmPassword}
                      onChange={(e) => setConfirmPassword(e.target.value)}
                      required
                    />
                  </div>
                  <button type="submit" className="btn btn-primary" disabled={changingPassword}>
                    {changingPassword ? 'Updating...' : 'Update Password'}
                  </button>
                </form>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
