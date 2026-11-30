"""
Pydantic models for structured output from agents.
These schemas define the JSON format that agents return.
"""
from pydantic import BaseModel, Field
from typing import List, Optional, Literal


class DiagnosisIssue(BaseModel):
    """A single performance issue identified and addressed in diagnosis."""
    problem: str = Field(description="Brief description of the performance bottleneck identified")
    fix_applied: str = Field(description="Brief summary of the fix that was implemented (1-2 sentences)")


class DiagnosisReport(BaseModel):
    """Diagnosis report from DiagnosisAgent.
    Since DiagnosisAgent now directly implements code changes, this report is a brief summary
    of what was identified and fixed, rather than a detailed strategy for another agent to implement.
    """
    issues: Optional[List[DiagnosisIssue]] = Field(
        default=None,
        description="List of performance issues addressed (max 2). Empty or None means no issues found."
    )
    conclusion: Optional[Literal["NO_PERFORMANCE_ISSUE"]] = Field(
        default=None,
        description="Set to 'NO_PERFORMANCE_ISSUE' if no performance issues are found"
    )


class TestFinderResponse(BaseModel):
    """Response from TestFinderAgent."""
    unittest_file: Optional[str] = Field(
        default=None,
        description="Path to the unit test file, or null if not found"
    )
    benchmark_file: Optional[str] = Field(
        default=None,
        description="Path to the benchmark file, or null if not found"
    )


class ReflectionResponse(BaseModel):
    """Short-term reflection after an optimization round."""
    implementation_lessons: Optional[List[str]] = Field(
        default=None,
        description="List of implementation-focused lessons (build, test, correctness). Omit or use null if none."
    )
    performance_lessons: Optional[List[str]] = Field(
        default=None,
        description="List of performance-focused lessons (speedup, bottlenecks, scalability). Omit or use null if none."
    )
