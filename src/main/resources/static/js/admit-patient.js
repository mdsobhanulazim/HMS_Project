// Called when gender is selected
// Loads wards matching the selected gender
function loadWards() {
    const gender = document.getElementById('gender').value;
    const wardSelect = document.getElementById('wardId');
    const wardStatus = document.getElementById('wardStatus');

    // Reset ward dropdown
    wardSelect.innerHTML = '<option value="">Select ward</option>';
    wardStatus.textContent = '';
    wardStatus.className = 'ward-status';

    // Only load if gender is selected
    if (!gender) return;

    // Call backend to get wards by gender
    fetch(`/admin/patients/wards-by-gender/${gender}`)
        .then(response => response.json())
        .then(wards => {
            if (wards.length === 0) {
                wardSelect.innerHTML =
                    '<option value="">No wards available</option>';
                return;
            }
            // Add each ward to dropdown
            wards.forEach(ward => {
                const option = document.createElement('option');
                option.value = ward.id;
                option.textContent = ward.wardName;
                wardSelect.appendChild(option);
            });
        })
        .catch(error => {
            console.error('Error loading wards:', error);
        });
}

// Called when ward is selected
// Checks if ward is full or has available space
function checkWardStatus() {
    const wardId = document.getElementById('wardId').value;
    const wardStatus = document.getElementById('wardStatus');
    const submitBtn = document.getElementById('submitBtn');

    // Reset status
    wardStatus.textContent = '';
    wardStatus.className = 'ward-status';

    // Only check if ward is selected
    if (!wardId) return;

    // Call backend to check ward status
    fetch(`/admin/patients/ward-status/${wardId}`)
        .then(response => response.text())
        .then(status => {
            wardStatus.textContent = status;

            if (status === 'FULL') {
                // Show red warning and disable submit
                wardStatus.classList.add('ward-full');
                submitBtn.disabled = true;
                submitBtn.style.opacity = '0.5';
                submitBtn.style.cursor = 'not-allowed';
            } else {
                // Show green available message
                wardStatus.classList.add('ward-available');
                submitBtn.disabled = false;
                submitBtn.style.opacity = '1';
                submitBtn.style.cursor = 'pointer';
            }
        })
        .catch(error => {
            console.error('Error checking ward status:', error);
        });
}

// Called when team is selected
// Loads doctors belonging to that team
// and shows the consultant separately
function loadDoctors() {
    const teamId = document.getElementById('teamId').value;
    const doctorSelect = document.getElementById('doctorId');
    const consultantInfo = document.getElementById('consultantInfo');
    const consultantName = document.getElementById('consultantName');

    // Reset doctor dropdown
    doctorSelect.innerHTML =
        '<option value="">Select doctor</option>';
    consultantInfo.style.display = 'none';

    if (!teamId) return;

    fetch(`/admin/patients/doctors-by-team/${teamId}`)
        .then(response => response.json())
        .then(doctors => {
            console.log('Doctors received:', doctors);

            if (doctors.length === 0) {
                doctorSelect.innerHTML =
                    '<option value="">No doctors in team</option>';
                return;
            }

            doctors.forEach(doctor => {
                const option = document.createElement('option');

                // Use correct field names from entity
                option.value = doctor.id;
                option.textContent = doctor.fullName
                    + (doctor.role === 'JUNIOR'
                        ? ' (' + doctor.grade + ')' : '');
                doctorSelect.appendChild(option);

                // Show consultant info
                if (doctor.role === 'CONSULTANT') {
                    consultantName.textContent = doctor.fullName;
                    consultantInfo.style.display = 'flex';
                }
            });
        })
        .catch(error => {
            console.error('Error loading doctors:', error);
        });
}