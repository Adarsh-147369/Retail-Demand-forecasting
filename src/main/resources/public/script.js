// Global variable to store chart instance
let demandChart = null;

/**
 * Upload CSV file to the server
 */
function uploadFile() {
    const fileInput = document.getElementById('fileInput');
    const uploadMessage = document.getElementById('uploadMessage');
    const trainButton = document.getElementById('trainButton');
    
    // Validate file selection
    if (!fileInput.files || fileInput.files.length === 0) {
        showMessage(uploadMessage, 'Please select a CSV file to upload.', 'error');
        return;
    }
    
    const file = fileInput.files[0];
    
    // Validate file type
    if (!file.name.endsWith('.csv')) {
        showMessage(uploadMessage, 'Please select a valid CSV file.', 'error');
        return;
    }
    
    // Create FormData and append file
    const formData = new FormData();
    formData.append('file', file);
    
    // Show loading indicator
    showMessage(uploadMessage, 'Uploading file... <span class="loading"></span>', 'success');
    trainButton.disabled = true;
    
    // Send file to server
    fetch('/upload', {
        method: 'POST',
        body: formData
    })
    .then(response => {
        if (!response.ok) {
            return response.json().then(err => {
                throw new Error(err.error || 'Upload failed');
            });
        }
        return response.json();
    })
    .then(data => {
        if (data.success) {
            showMessage(uploadMessage, `File uploaded successfully! ${data.count} records loaded.`, 'success');
            displayPreview(data.preview);
            trainButton.disabled = false;
        } else {
            showMessage(uploadMessage, data.error || 'Upload failed', 'error');
        }
    })
    .catch(error => {
        console.error('Upload error:', error);
        showMessage(uploadMessage, `Error: ${error.message}`, 'error');
    });
}

/**
 * Display preview of uploaded data
 */
function displayPreview(previewData) {
    const previewSection = document.getElementById('previewSection');
    const previewBody = document.getElementById('previewBody');
    
    // Clear existing preview
    previewBody.innerHTML = '';
    
    // Populate preview table
    previewData.forEach(record => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${record.productId}</td>
            <td>${formatDate(record.date)}</td>
            <td>${record.storeId}</td>
            <td>${record.salesQuantity}</td>
            <td>$${record.price.toFixed(2)}</td>
            <td>${record.promotions}</td>
            <td>${record.seasonalityFactors}</td>
        `;
        previewBody.appendChild(row);
    });
    
    // Show preview section
    previewSection.classList.remove('hidden');
}

/**
 * Train the machine learning model
 */
function trainModel() {
    const trainMessage = document.getElementById('trainMessage');
    const trainButton = document.getElementById('trainButton');
    const predictButton = document.getElementById('predictButton');
    
    // Show loading indicator
    showMessage(trainMessage, 'Training model... This may take a moment. <span class="loading"></span>', 'success');
    trainButton.disabled = true;
    
    // Send training request
    fetch('/train', {
        method: 'POST'
    })
    .then(response => {
        if (!response.ok) {
            return response.json().then(err => {
                throw new Error(err.error || 'Training failed');
            });
        }
        return response.json();
    })
    .then(data => {
        if (data.success) {
            const timeInSeconds = (data.trainingTimeMs / 1000).toFixed(2);
            showMessage(
                trainMessage, 
                `${data.message} Training completed in ${timeInSeconds} seconds. Processed ${data.recordsProcessed} records.`, 
                'success'
            );
            predictButton.disabled = false;
            trainButton.disabled = false;
        } else {
            showMessage(trainMessage, data.message || 'Training failed', 'error');
            trainButton.disabled = false;
        }
    })
    .catch(error => {
        console.error('Training error:', error);
        showMessage(trainMessage, `Error: ${error.message}`, 'error');
        trainButton.disabled = false;
    });
}

/**
 * Predict demand for next 7 days
 */
function predict() {
    const productIdInput = document.getElementById('productId');
    const predictMessage = document.getElementById('predictMessage');
    const predictButton = document.getElementById('predictButton');
    
    // Validate product ID
    const productId = productIdInput.value.trim();
    if (!productId || isNaN(productId)) {
        showMessage(predictMessage, 'Please enter a valid Product ID.', 'error');
        return;
    }
    
    // Show loading indicator
    showMessage(predictMessage, 'Generating predictions... <span class="loading"></span>', 'success');
    predictButton.disabled = true;
    
    // Send prediction request
    fetch('/predict', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        body: `productId=${encodeURIComponent(productId)}`
    })
    .then(response => {
        if (!response.ok) {
            return response.json().then(err => {
                throw new Error(err.error || 'Prediction failed');
            });
        }
        return response.json();
    })
    .then(predictions => {
        if (Array.isArray(predictions) && predictions.length > 0) {
            showMessage(predictMessage, 'Predictions generated successfully!', 'success');
            displayPredictionTable(predictions);
            renderChart(predictions);
        } else {
            showMessage(predictMessage, 'No predictions returned. Please check the Product ID.', 'warning');
        }
        predictButton.disabled = false;
    })
    .catch(error => {
        console.error('Prediction error:', error);
        showMessage(predictMessage, `Error: ${error.message}`, 'error');
        predictButton.disabled = false;
    });
}

/**
 * Display prediction results in table
 */
function displayPredictionTable(predictions) {
    const resultsSection = document.getElementById('resultsSection');
    const resultsBody = document.getElementById('resultsBody');
    
    // Clear existing results
    resultsBody.innerHTML = '';
    
    // Populate results table
    predictions.forEach(prediction => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${formatDate(prediction.date)}</td>
            <td>${Math.round(prediction.predictedDemand)}</td>
        `;
        resultsBody.appendChild(row);
    });
    
    // Show results section
    resultsSection.classList.remove('hidden');
}

/**
 * Render line chart using Chart.js
 */
function renderChart(predictions) {
    const ctx = document.getElementById('demandChart').getContext('2d');
    
    // Destroy existing chart if it exists
    if (demandChart) {
        demandChart.destroy();
    }
    
    // Extract dates and demand values
    const labels = predictions.map(p => formatDate(p.date));
    const data = predictions.map(p => Math.round(p.predictedDemand));
    
    // Create new chart
    demandChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Predicted Demand',
                data: data,
                borderColor: 'rgb(102, 126, 234)',
                backgroundColor: 'rgba(102, 126, 234, 0.1)',
                borderWidth: 3,
                tension: 0.4,
                fill: true,
                pointRadius: 5,
                pointHoverRadius: 7,
                pointBackgroundColor: 'rgb(102, 126, 234)',
                pointBorderColor: '#fff',
                pointBorderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: true,
                    position: 'top',
                    labels: {
                        font: {
                            size: 14,
                            weight: 'bold'
                        },
                        color: '#374151'
                    }
                },
                title: {
                    display: true,
                    text: '7-Day Demand Forecast',
                    font: {
                        size: 18,
                        weight: 'bold'
                    },
                    color: '#667eea',
                    padding: {
                        top: 10,
                        bottom: 20
                    }
                },
                tooltip: {
                    backgroundColor: 'rgba(0, 0, 0, 0.8)',
                    titleFont: {
                        size: 14
                    },
                    bodyFont: {
                        size: 13
                    },
                    padding: 12,
                    cornerRadius: 8,
                    callbacks: {
                        label: function(context) {
                            return 'Demand: ' + context.parsed.y + ' units';
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    title: {
                        display: true,
                        text: 'Predicted Demand (units)',
                        font: {
                            size: 14,
                            weight: 'bold'
                        },
                        color: '#374151'
                    },
                    ticks: {
                        font: {
                            size: 12
                        },
                        color: '#6b7280'
                    },
                    grid: {
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                },
                x: {
                    title: {
                        display: true,
                        text: 'Date',
                        font: {
                            size: 14,
                            weight: 'bold'
                        },
                        color: '#374151'
                    },
                    ticks: {
                        font: {
                            size: 12
                        },
                        color: '#6b7280'
                    },
                    grid: {
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                }
            }
        }
    });
}

/**
 * Show message with appropriate styling
 */
function showMessage(element, message, type) {
    element.innerHTML = message;
    element.className = `message ${type}`;
    element.style.display = 'block';
}

/**
 * Format date string for display
 */
function formatDate(dateString) {
    // Handle different date formats
    if (!dateString) return '';
    
    // If it's an array [year, month, day], convert to date
    if (Array.isArray(dateString)) {
        const [year, month, day] = dateString;
        const date = new Date(year, month - 1, day);
        return date.toLocaleDateString('en-US', { 
            year: 'numeric', 
            month: 'short', 
            day: 'numeric' 
        });
    }
    
    // If it's a string, parse it
    const date = new Date(dateString);
    if (!isNaN(date.getTime())) {
        return date.toLocaleDateString('en-US', { 
            year: 'numeric', 
            month: 'short', 
            day: 'numeric' 
        });
    }
    
    // Return as-is if parsing fails
    return dateString;
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', function() {
    // Enable predict button if model is already loaded
    const modelStatus = document.querySelector('.model-status');
    if (modelStatus && modelStatus.classList.contains('model-loaded')) {
        document.getElementById('predictButton').disabled = false;
    }
});
