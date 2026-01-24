# Macropad4s

A Scala Native application for intercepting and handling input events from programmable macro keyboards (macropads).

This project demonstrates how to use Scala Native to directly interact with Linux input devices at a low level, enabling custom keyboard shortcuts and device control without relying on proprietary manufacturer software.

## Installation

The project includes an installation script that sets up the macropad4s service to run automatically at boot. The service uses the existing binary in the current directory.

### Prerequisites
- Root privileges (or sudo access)
- Linux system with access to input devices
- The compiled binary `org.polyvariant.macropad4s.App` in the current directory

### Installation Steps

1. Make sure you have the compiled binary:
   ```bash
   ls -la org.polyvariant.macropad4s.App
   ```

2. Run the installation script with root privileges:
   ```bash
   sudo ./install-macropad4s.sh
   ```

3. Optionally, start the service immediately after installation:
   ```bash
   sudo ./install-macropad4s.sh -s
   ```

### Installation Script Options

The installation script supports several options:

- `-h` or `--help`: Show help information
- `-s` or `--start`: Start the service immediately after installation (default: no)
- `-f` or `--force`: Force installation without confirmation prompts

Example usage:
```bash
# Install without starting service
sudo ./install-macropad4s.sh

# Install and start service immediately  
sudo ./install-macropad4s.sh -s

# Force installation without prompts
sudo ./install-macropad4s.sh -f
```

The script will:
1. Create a systemd service file in `/etc/systemd/system/`
2. Set proper permissions on the service file
3. Reload the systemd daemon
4. Enable the service to start at boot
5. Optionally start the service immediately
6. Set up proper device permissions for input devices

### Manual Setup (Alternative)

If you prefer manual setup, you can create a systemd service manually by copying the content from `org.polyvariant.macropad4s.service` or by creating your own service file with the following content:

```ini
[Unit]
Description=Macropad4s - Custom Keyboard Macro Pad
Documentation=https://github.com/polyvariant/macropad4s
After=multi-user.target

[Service]
Type=simple
User=root
Group=root
ExecStart=/path/to/your/org.polyvariant.macropad4s.App --device /dev/input/event11
Restart=always
RestartSec=5

# Logging configuration
StandardOutput=journal
StandardError=journal

# Environment variables for logging
Environment=LOG_LEVEL=INFO

[Install]
WantedBy=multi-user.target
```

Then enable and start the service:
```bash
sudo systemctl daemon-reload
sudo systemctl enable macropad4s.service
sudo systemctl start macropad4s.service
```

## Features

- Direct Linux input device access using Scala Native and ioctl system calls
- Functional programming approach with Cats Effect and FS2
- Event-driven keyboard handling with exclusive device access
- Support for custom key mappings and actions
- Native executable for efficient performance
- Secure alternative to proprietary manufacturer software

## How It Works

The application:
1. Opens a specified input device path (e.g., `/dev/input/event11`)
2. Uses `EVIOCGRAB` ioctl to grab the device exclusively, preventing other programs from receiving input events
3. Processes input events in a streaming fashion using FS2
4. Performs custom actions based on key presses (e.g. volume control)

## Getting Started

### Prerequisites

- Linux system with access to input devices
- Scala Native 0.5.x
- Root privileges or udev rules for accessing input devices
- Scala installed https://www.scala-lang.org/download/

### Building

```bash
# Compile the project
scala compile

# Create a native executable
scala --power package

# Clean build artifacts
scala clean
```

### Running

```bash
# Run the application (requires proper permissions to access input devices)
scala run main.scala

# Or run the pre-built native executable
./org.polyvariant.macropad4s.App

# Run with a specific input device path
./org.polyvariant.macropad4s.App /dev/input/event0
```

## Example Usage

By default, the application listens to events on `/dev/input/event11` and handles:
- Key 1: Decreases volume
- Key 3: Increases volume

You can modify these mappings in `main.scala` to suit your needs.

## Device Detection

To find your specific input device, you can use:
```bash
# Find your device by vendor and product ID
VENDOR="514c"; PRODUCT="8851"; for ev in /dev/input/event*; do udevadm info -q property -n "$ev" | grep -q "ID_VENDOR_ID=${VENDOR}" && udevadm info -q property -n "$ev" | grep -q "ID_MODEL_ID=${PRODUCT}" && echo "$ev"; done
```

## Architecture

The application is built with:
- **Scala Native** - For low-level system access using ioctl calls
- **Cats Effect** - For functional effects and resource management
- **FS2** - For streaming input processing
- **Scala CLI** - For dependency management and build

