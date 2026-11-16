#!/usr/bin/env python3
"""Incremental local Graphify AST map; deliberately never calls a model API."""
from pathlib import Path
import subprocess,shutil
root=Path(__file__).resolve().parents[1]
scratch=root/'build/project-map'
out=root/'project-map';out.mkdir(exist_ok=True)
subprocess.run(['graphify','extract',str(root),'--code-only','--no-cluster','--max-workers','2','--out',str(scratch)],check=True)
shutil.copy2(scratch/'graphify-out/graph.json',out/'graph.json')
subprocess.run(['graphify','tree','--graph',str(out/'graph.json'),'--output',str(out/'index.html'),'--label','CAPE OPS'],check=True)
