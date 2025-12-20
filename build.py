#!/usr/bin/env python3
"""
Build automation for bilgisayarKavramlari Java project.

This script provides:
- Clean builds with proper dependency management
- Incremental compilation support
- Validation of build artifacts
- Error reporting with context
- Cross-platform compatibility
"""

import os
import sys
import subprocess
import shutil
from pathlib import Path
from typing import List, Tuple, Optional

# Project structure
PROJECT_ROOT = Path(__file__).parent.absolute()
SRC_DIR = PROJECT_ROOT / "src"
OUT_DIR = PROJECT_ROOT / "out"
BUILD_LOG = PROJECT_ROOT / "build.log"

# Color codes for terminal output
class Colors:
    HEADER = '\033[95m'
    OKBLUE = '\033[94m'
    OKCYAN = '\033[96m'
    OKGREEN = '\033[92m'
    WARNING = '\033[93m'
    FAIL = '\033[91m'
    ENDC = '\033[0m'
    BOLD = '\033[1m'

def print_header(msg: str) -> None:
    """Print formatted header message."""
    print(f"{Colors.HEADER}{Colors.BOLD}{'=' * 60}{Colors.ENDC}")
    print(f"{Colors.HEADER}{Colors.BOLD}{msg:^60}{Colors.ENDC}")
    print(f"{Colors.HEADER}{Colors.BOLD}{'=' * 60}{Colors.ENDC}\n")

def print_success(msg: str) -> None:
    """Print success message."""
    print(f"{Colors.OKGREEN}✓ {msg}{Colors.ENDC}")

def print_error(msg: str) -> None:
    """Print error message."""
    print(f"{Colors.FAIL}✗ {msg}{Colors.ENDC}", file=sys.stderr)

def print_warning(msg: str) -> None:
    """Print warning message."""
    print(f"{Colors.WARNING}⚠ {msg}{Colors.ENDC}")

def print_info(msg: str) -> None:
    """Print info message."""
    print(f"{Colors.OKBLUE}ℹ {msg}{Colors.ENDC}")

def check_java_available() -> bool:
    """Verify Java compiler is available."""
    try:
        result = subprocess.run(
            ["javac", "-version"],
            capture_output=True,
            text=True,
            timeout=5
        )
        version = result.stderr.strip() if result.stderr else result.stdout.strip()
        print_info(f"Java compiler found: {version}")
        return result.returncode == 0
    except (subprocess.TimeoutExpired, FileNotFoundError):
        print_error("Java compiler (javac) not found in PATH")
        return False

def clean_build() -> bool:
    """Remove all build artifacts."""
    print_info("Cleaning build directory...")
    try:
        if OUT_DIR.exists():
            shutil.rmtree(OUT_DIR)
            print_success(f"Removed {OUT_DIR}")
        
        if BUILD_LOG.exists():
            BUILD_LOG.unlink()
            print_success(f"Removed {BUILD_LOG}")
        
        return True
    except Exception as e:
        print_error(f"Failed to clean: {e}")
        return False

def find_java_files() -> List[Path]:
    """Find all Java source files."""
    java_files = list(SRC_DIR.rglob("*.java"))
    print_info(f"Found {len(java_files)} Java source files")
    return java_files

def compile_project(java_files: List[Path], verbose: bool = False) -> Tuple[bool, str]:
    """
    Compile all Java files.
    
    Returns:
        Tuple of (success, error_message)
    """
    if not java_files:
        return False, "No Java files found to compile"
    
    # Create output directory
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    
    # Build compile command
    cmd = ["javac", "-d", str(OUT_DIR), "-Xlint:deprecation", "-Xlint:unchecked"]
    cmd.extend([str(f) for f in java_files])
    
    if verbose:
        print_info(f"Compile command: {' '.join(cmd)}")
    
    try:
        result = subprocess.run(
            cmd,
            capture_output=True,
            text=True,
            timeout=60
        )
        
        # Log output
        with open(BUILD_LOG, 'w', encoding='utf-8') as log:
            log.write("=== BUILD LOG ===\n")
            log.write(f"Command: {' '.join(cmd)}\n\n")
            log.write("=== STDOUT ===\n")
            log.write(result.stdout)
            log.write("\n=== STDERR ===\n")
            log.write(result.stderr)
            log.write(f"\n=== EXIT CODE: {result.returncode} ===\n")
        
        if result.returncode == 0:
            return True, ""
        else:
            return False, result.stderr
            
    except subprocess.TimeoutExpired:
        return False, "Compilation timed out after 60 seconds"
    except Exception as e:
        return False, f"Compilation error: {e}"

def validate_build() -> Tuple[bool, List[str]]:
    """
    Validate build artifacts.
    
    Returns:
        Tuple of (success, list of class files)
    """
    if not OUT_DIR.exists():
        return False, []
    
    class_files = list(OUT_DIR.rglob("*.class"))
    return len(class_files) > 0, class_files

def main() -> int:
    """Main build entry point."""
    import argparse
    
    parser = argparse.ArgumentParser(
        description="Build automation for bilgisayarKavramlari",
        formatter_class=argparse.RawDescriptionHelpFormatter
    )
    parser.add_argument(
        "--clean",
        action="store_true",
        help="Clean build artifacts before compiling"
    )
    parser.add_argument(
        "--verbose",
        "-v",
        action="store_true",
        help="Enable verbose output"
    )
    parser.add_argument(
        "--check-only",
        action="store_true",
        help="Only check if Java is available, don't build"
    )
    
    args = parser.parse_args()
    
    print_header("Build Automation - bilgisayarKavramlari")
    
    # Check Java availability
    if not check_java_available():
        return 1
    
    if args.check_only:
        print_success("Environment check passed")
        return 0
    
    # Clean if requested
    if args.clean:
        if not clean_build():
            return 1
    
    # Find source files
    java_files = find_java_files()
    if not java_files:
        print_error("No Java source files found")
        return 1
    
    # Compile
    print_info("Compiling project...")
    success, error_msg = compile_project(java_files, args.verbose)
    
    if not success:
        print_error("Compilation failed!")
        print_error(error_msg)
        print_info(f"Full build log written to: {BUILD_LOG}")
        return 1
    
    print_success("Compilation successful")
    
    # Validate
    print_info("Validating build artifacts...")
    valid, class_files = validate_build()
    
    if not valid:
        print_error("Build validation failed: no class files generated")
        return 1
    
    print_success(f"Build validated: {len(class_files)} class files generated")
    
    # Summary
    print(f"\n{Colors.OKGREEN}{Colors.BOLD}Build completed successfully!{Colors.ENDC}")
    print(f"{Colors.OKBLUE}Output directory: {OUT_DIR}{Colors.ENDC}")
    print(f"{Colors.OKBLUE}Class files: {len(class_files)}{Colors.ENDC}\n")
    
    return 0

if __name__ == "__main__":
    sys.exit(main())
