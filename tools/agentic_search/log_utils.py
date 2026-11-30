import logging
import os

"""
Simple logging utility for AgenticSPE.

All workflow/agent logs should go through this logger instead of printing
directly to stdout, so they can be captured to a single log file and
visualized later by tools like `log_visualizer.py`.
"""

LOG_FILE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "example.log")

_logger = logging.getLogger("agentic_spe")

if not _logger.handlers:
    # Configure logger only once
    _logger.setLevel(logging.INFO)
    file_handler = logging.FileHandler(LOG_FILE, encoding="utf-8")
    formatter = logging.Formatter(
        "%(asctime)s [%(levelname)s] %(name)s - %(message)s",
        datefmt="%Y-%m-%d %H:%M:%S",
    )
    file_handler.setFormatter(formatter)
    _logger.addHandler(file_handler)
    # Avoid propagating to root logger (which may print to stderr)
    _logger.propagate = False


def get_logger() -> logging.Logger:
    """Return the shared workflow logger."""
    return _logger