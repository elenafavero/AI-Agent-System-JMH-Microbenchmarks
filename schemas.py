from pydantic import BaseModel
from typing import List

class MethodItem(BaseModel):
    class_name: str 
    method: str
    source: str

class MethodNameList(BaseModel):
    methods: List[MethodItem]


class RankedBenchmarks(BaseModel):
    benchmarks:  List[MethodItem]
