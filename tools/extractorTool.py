import os
import re
import javalang

RXJAVA = 0
LOG4J = 0
KAFKA = 0
TDIGEST = 0
STREAMALG = 1





# ===============================
# Cleaning utilities
# ===============================

def strip_annotations_and_nonstandard_generics(code):
    code = re.sub(r'@\w+(?:\([^)]*\))?', '', code)
    code = re.sub(r'<@[\w\s]+', '<', code)
    return code



# ===============================
# Static Metrics
# ===============================

def compute_method_loc(method_node):
    """
    Number of executable statements.
    Much better than raw line counting.
    """
    if not method_node.body:
        return 0
    return len(method_node.body)


def compute_loop_depth(node, depth=0):
    """
    Computes maximum nested loop depth.
    """
    max_depth = depth

    for child in node.children:
        if isinstance(child, list):
            for c in child:
                if hasattr(c, "children"):
                    max_depth = max(
                        max_depth,
                        compute_loop_depth(c, depth)
                    )

        elif hasattr(child, "children"):
            new_depth = depth

            if type(child).__name__ in [
                "ForStatement",
                "WhileStatement",
                "DoStatement"
            ]:
                new_depth += 1

            max_depth = max(
                max_depth,
                compute_loop_depth(child, new_depth)
            )

    return max_depth


BRANCH_NODES = (
    javalang.tree.IfStatement,
    javalang.tree.ForStatement,
    javalang.tree.WhileStatement,
    javalang.tree.DoStatement,
    javalang.tree.SwitchStatement,
    javalang.tree.CatchClause,
    javalang.tree.TernaryExpression
)


def compute_cyclomatic_complexity(method_node):
    """
    McCabe Cyclomatic Complexity approximation.
    """
    complexity = 1

    for _, node in method_node:
        if isinstance(node, BRANCH_NODES):
            complexity += 1

    return complexity


# ===============================
# Type utilities
# ===============================

def type_to_string(t):
    if hasattr(t, "arguments") and t.arguments:
        args = ', '.join(
            type_to_string(a.type) if a.type else '?'
            for a in t.arguments
        )
        return f"{t.name}<{args}>"
    return t.name


# ===============================
# Visibility checks 
# ===============================

def is_public_method(method_node):
    modifiers = method_node.modifiers or set()
    return "public" in modifiers


def is_public_type(type_node):
    modifiers = getattr(type_node, "modifiers", set()) or set()
    return "public" in modifiers


def belongs_to_public_top_level_class(path):
    """
    Ensures:
    - class is public
    - NOT inner class
    """
    types = [
        n for n in path
        if isinstance(n, javalang.tree.TypeDeclaration)
    ]

    if not types:
        return False

    # must be top-level class only
    if len(types) > 1:
        return False

    return is_public_type(types[0])


# ===============================
# Main Extractor
# ===============================

# it does not extract costructors, but only methods
def extractorTool(project_path):

    target_signatures = None  # set to None to extract all methods

    methods = []
    if RXJAVA:
        source_code_path = os.path.join(project_path, "src", "main", "java", "io", "reactivex", "rxjava3")
    elif LOG4J:
        source_code_path = project_path
    elif KAFKA:
        source_code_path = project_path
    elif TDIGEST:
        source_code_path = os.path.join(project_path, "src", "main", "java", "com", "tdunning", "math", "stats")
    elif STREAMALG:
        source_code_path = project_path

    print(f"Extracting methods from: {source_code_path}")

    for root, _, files in os.walk(source_code_path):

        for file in files:
            if not file.endswith(".java"):
                continue

            path = os.path.join(root, file)

            try:
                with open(path, "r", encoding="utf-8") as f:
                    content = f.read()

                content = strip_annotations_and_nonstandard_generics(content)
                tree = javalang.parse.parse(content)

                package_name = tree.package.name if tree.package else "default"

                for path_nodes, method_node in tree.filter(javalang.tree.MethodDeclaration):
                    # ---- must be public method ----
                    if not is_public_method(method_node):
                        continue

                    # ---- must belong to public TOP LEVEL class ----
                    if not belongs_to_public_top_level_class(path_nodes):
                        continue

                    if not method_node.body:
                        continue

                    # enclosing class
                    enclosing_class = [
                        n for n in path_nodes
                        if isinstance(n, javalang.tree.TypeDeclaration)
                    ][0]

                    class_name = enclosing_class.name
                    class_full_name = f"{package_name}.{class_name}"

                    # ===== parameters =====
                    params = []
                    for p in method_node.parameters:
                        if hasattr(p.type, "name"):
                            type_name = p.type.name
                        else:
                            type_name = str(p.type)

                        dims = getattr(p.type, "dimensions", [])
                        if dims:
                            type_name += "[]" * len(dims)

                        params.append(type_name)

                    param_str = ", ".join(params) if params else "NoArgs"
                    signature = f"{class_name}.{method_node.name}({param_str})"

                
                    if target_signatures is not None:
                        if signature not in target_signatures:
                            continue

                    start_line = method_node.position.line
                    end_line = get_method_end_line(method_node)


                    methods.append({
                        "package": package_name,
                        "class_name": class_name,
                        "class_full_name": class_full_name,
                        "method": method_node.name,
                        "signature": signature,
                        "params": params,
                        "source_file": path,
                        "start_line": start_line,
                        "end_line": end_line
                    })


            # usually these files do not contain methods (from what i've understood)
            except Exception as e:
                continue
    print(f"Extracted {len(methods)} methods from the project.")
   
    return methods




def short_param_name(param_str):
    param_str = param_str.replace("@NonNull", "")
    match = re.search(r'(\w+)', param_str)
    return match.group(1) if match else "Arg"


def get_method_end_line(method_node):
    if not method_node.body:
        return method_node.position.line

    max_line = method_node.position.line

    for path, node in method_node:
        if hasattr(node, "position") and node.position:
            max_line = max(max_line, node.position.line)

    return max_line