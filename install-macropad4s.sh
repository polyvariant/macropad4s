#!/bin/bash

# Macropad4s Installation Script
# This script installs the macropad4s service to run at boot and sets up proper permissions

set -euo pipefail

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Script constants
SERVICE_NAME="org.polyvariant.macropad4s.service"
SERVICE_FILE="/etc/systemd/system/macropad4s.service"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BINARY_PATH="$SCRIPT_DIR/modules/app/target/scala-3.3.7/app"

# Function to print colored output
print_status() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if running as root
check_root() {
    if [[ $EUID -ne 0 ]]; then
        print_error "This script must be run as root (use sudo)"
        exit 1
    fi
}

# Function to validate binary exists
validate_binary() {
    if [[ ! -f "$BINARY_PATH" ]]; then
        print_error "Binary not found at $BINARY_PATH"
        print_warning "Make sure you're in the correct directory where the compiled binary is located"
        exit 1
    fi
    
    if [[ ! -x "$BINARY_PATH" ]]; then
        print_error "Binary at $BINARY_PATH is not executable"
        exit 1
    fi
}

# Function to create systemd service file
create_service_file() {
    print_status "Creating systemd service file at $SERVICE_FILE"
    
    # Create the service content with proper device path
    cat > "$SERVICE_FILE" << EOF
[Unit]
Description=Macropad4s - Custom Keyboard Macro Pad
Documentation=https://github.com/polyvariant/macropad4s
After=multi-user.target

[Service]
Type=simple
User=root
Group=root
ExecStart=$BINARY_PATH 514c 8851
Restart=always
RestartSec=5

# Logging configuration
StandardOutput=journal
StandardError=journal

# Environment variables for logging
Environment=LOG_LEVEL=INFO

[Install]
WantedBy=multi-user.target
EOF

    if [[ $? -ne 0 ]]; then
        print_error "Failed to create service file at $SERVICE_FILE"
        exit 1
    fi
    
    print_status "Service file created successfully"
}

# Function to set proper permissions on service file
set_service_permissions() {
    print_status "Setting proper permissions on service file"
    
    # Set ownership and permissions for the service file
    chown root:root "$SERVICE_FILE"
    chmod 644 "$SERVICE_FILE"
    
    if [[ $? -ne 0 ]]; then
        print_error "Failed to set permissions on service file"
        exit 1
    fi
    
    print_status "Service file permissions set successfully"
}

# Function to reload systemd daemon
reload_systemd() {
    print_status "Reloading systemd daemon"
    
    systemctl daemon-reload
    
    if [[ $? -ne 0 ]]; then
        print_error "Failed to reload systemd daemon"
        exit 1
    fi
    
    print_status "Systemd daemon reloaded successfully"
}

# Function to enable the service to start at boot
enable_service() {
    print_status "Enabling macropad4s service to start at boot"
    
    systemctl enable macropad4s.service
    
    if [[ $? -ne 0 ]]; then
        print_error "Failed to enable macropad4s service"
        exit 1
    fi
    
    print_status "macropad4s service enabled successfully"
}

# Function to optionally start the service immediately
start_service() {
    print_status "Starting macropad4s service immediately"
    
    systemctl start macropad4s.service
    
    if [[ $? -ne 0 ]]; then
        print_error "Failed to start macropad4s service"
        exit 1
    fi
    
    print_status "macropad4s service started successfully"
}

# Function to set up device permissions for input devices
setup_device_permissions() {
    print_status "Setting up proper device permissions for input devices"
    
    # Create udev rules file if it doesn't exist
    UDEV_RULES="/etc/udev/rules.d/99-macropad4s.rules"
    
    cat > "$UDEV_RULES" << EOF
# Macropad4s - Allow access to macro pad input devices
KERNEL=="event*", SUBSYSTEM=="input", ENV{ID_INPUT_KEYBOARD}=="1", MODE="0666"
EOF

    if [[ $? -ne 0 ]]; then
        print_error "Failed to create udev rules file at $UDEV_RULES"
        exit 1
    fi
    
    # Set proper permissions on udev rules file
    chown root:root "$UDEV_RULES"
    chmod 644 "$UDEV_RULES"
    
    # Reload udev rules
    udevadm control --reload-rules
    udevadm trigger
    
    print_status "Device permissions set up successfully"
}

# Function to check if service is already installed
check_existing_installation() {
    if [[ -f "$SERVICE_FILE" ]]; then
        read -p "macropad4s service already exists. Do you want to overwrite it? (y/N): " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            print_status "Installation cancelled by user"
            exit 0
        fi
    fi
}

# Function to display usage information
usage() {
    cat << EOF
Usage: $0 [OPTIONS]

Options:
    -h, --help          Show this help message
    -s, --start       Start the service immediately after installation (default: no)
    -f, --force       Force installation without confirmation prompts

Examples:
    $0                  # Install without starting service
    $0 -s               # Install and start service immediately
    $0 -f               # Install with force option
EOF
}

# Main script logic
main() {
    local start_service_flag=false
    local force_install=false
    
    # Parse command line arguments
    while [[ $# -gt 0 ]]; do
        case $1 in
            -h|--help)
                usage
                exit 0
                ;;
            -s|--start)
                start_service_flag=true
                shift
                ;;
            -f|--force)
                force_install=true
                shift
                ;;
            *)
                print_error "Unknown option: $1"
                usage
                exit 1
                ;;
        esac
    done
    
    # Check if running as root
    check_root
    
    # Validate binary exists
    validate_binary
    
    # Check if we should ask for confirmation
    if [[ "$force_install" == false ]]; then
        check_existing_installation
    fi
    
    print_status "Starting macropad4s installation process..."
    
    # Create service file
    create_service_file
    
    # Set proper permissions on service file
    set_service_permissions
    
    # Reload systemd daemon
    reload_systemd
    
    # Enable the service to start at boot
    enable_service
    
    # Set up device permissions
    setup_device_permissions
    
    # Optionally start the service immediately
    if [[ "$start_service_flag" == true ]]; then
        start_service
    fi
    
    print_status "Installation completed successfully!"
    
    if [[ "$start_service_flag" == false ]]; then
        print_status "To start the service manually, run:"
        print_status "  sudo systemctl start macropad4s.service"
        print_status "To enable it to start automatically at boot (already done):"
        print_status "  sudo systemctl enable macropad4s.service"
    else
        print_status "Service is now running and enabled to start at boot."
    fi
    
    print_status "Installation complete!"
}

# Run main function with all arguments
main "$@"