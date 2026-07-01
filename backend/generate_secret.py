#!/usr/bin/env python3
"""Generate a cryptographically secure JWT secret and print it.

Usage:
    python generate_secret.py
"""
import secrets

if __name__ == "__main__":
    print(secrets.token_urlsafe(32))
