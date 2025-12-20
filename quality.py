#!/usr/bin/env python3
"""
Code quality checker for bilgisayarKavramlari Java project.

Performs static analysis to detect:
- Common anti-patterns
- Security vulnerabilities
- Code quality issues
- Style violations
- Potential bugs

Does NOT execute code - purely static analysis.
"""

import os
import re
import sys
from pathlib import Path
from typing import List, Dict, Tuple, Set
from dataclasses import dataclass
from enum import Enum

class Severity(Enum):
    CRITICAL = "CRITICAL"
    HIGH = "HIGH"
    MEDIUM = "MEDIUM"
    LOW = "LOW"
    INFO = "INFO"

@dataclass
class Issue:
    file: Path
    line: int
    severity: Severity
    category: str
    message: str
    code_snippet: str = ""

class Colors:
    CRITICAL = '\033[95m'
    HIGH = '\033[91m'
    MEDIUM = '\033[93m'
    LOW = '\033[94m'
    INFO = '\033[96m'
    ENDC = '\033[0m'
    BOLD = '\033[1m'

PROJECT_ROOT = Path(__file__).parent.absolute()
SRC_DIR = PROJECT_ROOT / "src"

class CodeQualityChecker:
    """Static code quality analyzer."""
    
    def __init__(self):
        self.issues: List[Issue] = []
        self.files_checked = 0
        
    def check_file(self, file_path: Path) -> None:
        """Analyze a single Java file."""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()
                lines = content.split('\n')
            
            self.files_checked += 1
            self._check_null_safety(file_path, lines)
            self._check_resource_leaks(file_path, lines)
            self._check_exception_handling(file_path, lines)
            self._check_thread_safety(file_path, lines)
            self._check_overflow_risks(file_path, lines)
            self._check_hardcoded_secrets(file_path, lines)
            self._check_code_quality(file_path, lines)
            
        except Exception as e:
            print(f"Error checking {file_path}: {e}", file=sys.stderr)
    
    def _check_null_safety(self, file: Path, lines: List[str]) -> None:
        """Check for null reference vulnerabilities."""
        for i, line in enumerate(lines, 1):
            # Unchecked parameter usage
            if re.search(r'public\s+\w+\([^)]*\)\s*{', line):
                # Check next few lines for direct usage without validation
                context = '\n'.join(lines[i:min(i+5, len(lines))])
                if not re.search(r'(if.*==\s*null|requireNonNull|Validators\.require)', context):
                    if re.search(r'\.\w+\(', context):  # Method call on parameter
                        self.issues.append(Issue(
                            file=file,
                            line=i,
                            severity=Severity.HIGH,
                            category="Null Safety",
                            message="Potential null dereference: parameter used without null check",
                            code_snippet=line.strip()
                        ))
    
    def _check_resource_leaks(self, file: Path, lines: List[str]) -> None:
        """Check for resource leaks."""
        scanner_opened = False
        scanner_closed = False
        scanner_line = 0
        
        for i, line in enumerate(lines, 1):
            if 'new Scanner(' in line:
                scanner_opened = True
                scanner_line = i
            if scanner_opened and '.close()' in line:
                scanner_closed = True
        
        if scanner_opened and not scanner_closed:
            self.issues.append(Issue(
                file=file,
                line=scanner_line,
                severity=Severity.MEDIUM,
                category="Resource Leak",
                message="Scanner opened but never closed - potential resource leak",
                code_snippet=""
            ))
    
    def _check_exception_handling(self, file: Path, lines: List[str]) -> None:
        """Check exception handling practices."""
        for i, line in enumerate(lines, 1):
            # Empty catch blocks
            if re.search(r'catch\s*\([^)]+\)\s*{?\s*}', line):
                self.issues.append(Issue(
                    file=file,
                    line=i,
                    severity=Severity.HIGH,
                    category="Exception Handling",
                    message="Empty catch block - errors silently swallowed",
                    code_snippet=line.strip()
                ))
            
            # Generic catch(Exception)
            if re.search(r'catch\s*\(\s*Exception\s+\w+\)', line):
                self.issues.append(Issue(
                    file=file,
                    line=i,
                    severity=Severity.MEDIUM,
                    category="Exception Handling",
                    message="Catching generic Exception - too broad",
                    code_snippet=line.strip()
                ))
    
    def _check_thread_safety(self, file: Path, lines: List[str]) -> None:
        """Check for thread safety issues."""
        has_static = False
        has_concurrent_access = False
        
        for i, line in enumerate(lines, 1):
            # Static mutable fields without synchronization
            if re.search(r'(private|public|protected)?\s+static\s+(?!final)\w+', line):
                if not re.search(r'Atomic|volatile|synchronized', line):
                    # Check if it's a counter or shared state
                    if re.search(r'(counter|count|total|shared|cache)', line, re.IGNORECASE):
                        has_static = True
                        self.issues.append(Issue(
                            file=file,
                            line=i,
                            severity=Severity.MEDIUM,
                            category="Thread Safety",
                            message="Static mutable field without thread-safety mechanism",
                            code_snippet=line.strip()
                        ))
    
    def _check_overflow_risks(self, file: Path, lines: List[str]) -> None:
        """Check for numeric overflow risks."""
        for i, line in enumerate(lines, 1):
            # Arithmetic without bounds checking
            if re.search(r'\w+\s*\+=\s*\w+', line) and 'int' in lines[max(0, i-5):i]:
                if not re.search(r'(Integer\.MAX_VALUE|Math\.addExact|check|validate)', 
                               '\n'.join(lines[max(0, i-3):min(i+3, len(lines))])):
                    self.issues.append(Issue(
                        file=file,
                        line=i,
                        severity=Severity.LOW,
                        category="Numeric Safety",
                        message="Potential integer overflow in accumulation",
                        code_snippet=line.strip()
                    ))
    
    def _check_hardcoded_secrets(self, file: Path, lines: List[str]) -> None:
        """Check for hardcoded secrets."""
        secret_patterns = [
            (r'password\s*=\s*["\'][^"\']+["\']', "Hardcoded password"),
            (r'api[_-]?key\s*=\s*["\'][^"\']+["\']', "Hardcoded API key"),
            (r'secret\s*=\s*["\'][^"\']+["\']', "Hardcoded secret"),
            (r'token\s*=\s*["\'][^"\']+["\']', "Hardcoded token"),
        ]
        
        for i, line in enumerate(lines, 1):
            for pattern, msg in secret_patterns:
                if re.search(pattern, line, re.IGNORECASE):
                    self.issues.append(Issue(
                        file=file,
                        line=i,
                        severity=Severity.CRITICAL,
                        category="Security",
                        message=msg,
                        code_snippet=line.strip()
                    ))
    
    def _check_code_quality(self, file: Path, lines: List[str]) -> None:
        """Check general code quality."""
        for i, line in enumerate(lines, 1):
            # Magic numbers
            if re.search(r'[^\w](\d{3,})[^\w]', line):
                if not re.search(r'(final|static final|const)', line):
                    self.issues.append(Issue(
                        file=file,
                        line=i,
                        severity=Severity.LOW,
                        category="Code Quality",
                        message="Magic number - consider extracting to named constant",
                        code_snippet=line.strip()
                    ))
            
            # Public mutable fields
            if re.search(r'public\s+(?!static\s+final)(?!final)\w+\s+\w+;', line):
                self.issues.append(Issue(
                    file=file,
                    line=i,
                    severity=Severity.MEDIUM,
                    category="Encapsulation",
                    message="Public mutable field - violates encapsulation",
                    code_snippet=line.strip()
                ))
    
    def generate_report(self) -> None:
        """Generate and print analysis report."""
        print(f"\n{Colors.BOLD}{'=' * 70}{Colors.ENDC}")
        print(f"{Colors.BOLD}{'CODE QUALITY REPORT':^70}{Colors.ENDC}")
        print(f"{Colors.BOLD}{'=' * 70}{Colors.ENDC}\n")
        
        print(f"Files analyzed: {self.files_checked}")
        print(f"Issues found: {len(self.issues)}\n")
        
        if not self.issues:
            print(f"{Colors.INFO}✓ No issues found! Code quality is excellent.{Colors.ENDC}\n")
            return
        
        # Group by severity
        by_severity: Dict[Severity, List[Issue]] = {}
        for issue in self.issues:
            if issue.severity not in by_severity:
                by_severity[issue.severity] = []
            by_severity[issue.severity].append(issue)
        
        # Print summary
        print("Summary by severity:")
        for severity in [Severity.CRITICAL, Severity.HIGH, Severity.MEDIUM, Severity.LOW, Severity.INFO]:
            if severity in by_severity:
                color = getattr(Colors, severity.name)
                count = len(by_severity[severity])
                print(f"  {color}{severity.name:8}{Colors.ENDC}: {count}")
        
        print(f"\n{Colors.BOLD}Detailed Issues:{Colors.ENDC}\n")
        
        # Print details
        for severity in [Severity.CRITICAL, Severity.HIGH, Severity.MEDIUM, Severity.LOW, Severity.INFO]:
            if severity not in by_severity:
                continue
            
            color = getattr(Colors, severity.name)
            print(f"{color}{Colors.BOLD}{severity.name} Issues:{Colors.ENDC}")
            
            for issue in by_severity[severity]:
                rel_path = issue.file.relative_to(PROJECT_ROOT)
                print(f"  {color}•{Colors.ENDC} {rel_path}:{issue.line}")
                print(f"    [{issue.category}] {issue.message}")
                if issue.code_snippet:
                    print(f"    Code: {issue.code_snippet[:80]}")
                print()

def main() -> int:
    """Main entry point."""
    print(f"{Colors.BOLD}Starting code quality analysis...{Colors.ENDC}\n")
    
    if not SRC_DIR.exists():
        print(f"Error: Source directory not found: {SRC_DIR}", file=sys.stderr)
        return 1
    
    checker = CodeQualityChecker()
    
    # Find and check all Java files
    java_files = list(SRC_DIR.rglob("*.java"))
    print(f"Found {len(java_files)} Java files to analyze\n")
    
    for file_path in java_files:
        checker.check_file(file_path)
    
    # Generate report
    checker.generate_report()
    
    # Return non-zero if critical or high severity issues found
    critical_or_high = [i for i in checker.issues 
                        if i.severity in [Severity.CRITICAL, Severity.HIGH]]
    
    if critical_or_high:
        print(f"{Colors.HIGH}⚠ Critical or high severity issues found!{Colors.ENDC}\n")
        return 1
    
    return 0

if __name__ == "__main__":
    sys.exit(main())
