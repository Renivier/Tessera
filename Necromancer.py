from __future__ import annotations
import sys
import gc
import ctypes
import types
import ast
from typing import (
    Annotated,
    Any,
    Callable,
    ClassVar,
    Final,
    Literal,
    Never,
    Optional,
    ParamSpec,
    Self,
    TypeAlias,
    TypeGuard,
    TypeVar,
    cast,
    overload,
)

_P: ParamSpec = ParamSpec("_P")
_R: TypeVar = TypeVar("_R", covariant=True)
_T_Soul: TypeVar = TypeVar("_T_Soul", bound=types.FunctionType)

VirtAddr: TypeAlias = Annotated[int, "CPython 64-bit virtual memory address", ctypes.c_void_p]
RefCountInt: TypeAlias = Annotated[int, "PyObject->ob_refcnt at offset 0x00"]
BytecodeCapsule: TypeAlias = Annotated[tuple[types.CodeType, VirtAddr], "Immutable PyCodeObject + raw ptr"]
PhylacteryMap: TypeAlias = Annotated[dict[type[Any], dict[str, BytecodeCapsule]], "Metaclass immortal vault"]

_PTR_SIZE: Final[Annotated[int, "sizeof(void*)"]] = ctypes.sizeof(ctypes.c_void_p)
_REFCNT_OFFSET: Final[Annotated[Literal[0], "ob_refcnt struct offset"]] = 0


def _abyssal_deref(
    addr: Annotated[VirtAddr, "Target memory address"],
) -> Annotated[ctypes.c_ssize_t, "Direct C-level signed word mapped over RAM"]:
    return ctypes.c_ssize_t.from_address(addr)


def _is_living_function(
    candidate: Annotated[object, "Unverified namespace attribute"],
) -> TypeGuard[Annotated[types.FunctionType, "Confirmed PyFunctionObject"]]:
    return isinstance(candidate, types.FunctionType)


class _LichMeta(type):
    _phylactery: ClassVar[PhylacteryMap] = {}

    def __new__(
        mcs: Annotated[type[_LichMeta], "Metaclass receiver"],
        name: Annotated[str, "Class identifier"],
        bases: Annotated[tuple[type[Any], ...], "MRO tuple"],
        namespace: Annotated[dict[str, Any], "Class symbol table"],
        **kwargs: Annotated[Any, "Metaclass kwargs"],
    ) -> Annotated[_LichMeta, "Constructed PyTypeObject"]:
        _ast_soul: Annotated[ast.Expression, "Synthetic AST lambda x: x ^ 0xDEAD"] = ast.Expression(
            body=ast.Lambda(
                args=ast.arguments(
                    posonlyargs=[],
                    args=[ast.arg(arg="_")],
                    vararg=None,
                    kwonlyargs=[],
                    kw_defaults=[],
                    kwarg=None,
                    defaults=[],
                ),
                body=ast.BinOp(
                    left=ast.Name(id="_", ctx=ast.Load()),
                    op=ast.BitXor(),
                    right=ast.Constant(value=0xDEAD),
                ),
            )
        )
        ast.fix_missing_locations(_ast_soul)
        namespace["__soul_cipher__"] = cast(
            Annotated[Callable[[int], int], "Compiled XOR closure cipher"],
            eval(compile(_ast_soul, "<astral_plane>", "eval")),
        )
        cls: Annotated[_LichMeta, "Allocated class object"] = super().__new__(mcs, name, bases, namespace, **kwargs)
        mcs._phylactery[cls] = {k: (v.__code__, id(v)) for k, v in namespace.items() if _is_living_function(v)}
        return cls


class Necromancer(metaclass=_LichMeta):
    __soul_cipher__: ClassVar[Annotated[Callable[[int], int], "AST-injected cipher"]]

    @staticmethod
    def _sever_soul(
        target_func: Annotated[_T_Soul, "Living function to lobotomize"],
    ) -> Annotated[tuple[VirtAddr, types.CodeType, RefCountInt], "Autopsy telemetry"]:
        code_obj: Annotated[types.CodeType, "Preserved PyCodeObject"] = target_func.__code__
        func_addr: Annotated[VirtAddr, "Raw PyFunctionObject pointer"] = id(target_func)
        target_func.__code__ = (lambda: None).__code__
        ref_field: Annotated[ctypes.c_ssize_t, "Live ob_refcnt overlay"] = _abyssal_deref(func_addr + _REFCNT_OFFSET)
        return (func_addr, code_obj, ref_field.value)

    @overload
    @classmethod
    def Reload(
        cls: Annotated[type[Self], "Necromancer class"],
        corpse_name: Annotated[Literal["dark_ritual"], "Target ritual symbol"],
        *,
        force_resurrect: Annotated[Literal[True], "C-API frame sync flag"] = True,
    ) -> Annotated[Callable[[int], int], "Reanimated dark_ritual callable"]: ...

    @overload
    @classmethod
    def Reload(
        cls: Annotated[type[Self], "Necromancer class"],
        corpse_name: Annotated[str, "Arbitrary dead symbol"],
        *,
        force_resurrect: Annotated[bool, "C-API frame sync toggle"] = True,
    ) -> Annotated[types.FunctionType, "Reanimated PyFunctionObject"]: ...

    @classmethod
    def Reload(
        cls: Annotated[type[Self], "Necromancer class"],
        corpse_name: Annotated[str, "Dead callable name"],
        *,
        force_resurrect: Annotated[bool, "Invoke PyFrame_LocalsToFast"] = True,
    ) -> Annotated[types.FunctionType | Callable[[int], int], "Resurrected callable"]:
        Φ: Annotated[types.FrameType, "Caller execution frame at stack depth 1"] = sys._getframe(1)
        Ω: Annotated[int, "Gen-2 GC sweep count"] = gc.collect(2)
        Ψ: Annotated[types.CodeType, "Recovered PyCodeObject from phylactery or heap"] = (
            cls._phylactery[cls][corpse_name][0]
            if corpse_name in cls._phylactery.get(cls, {})
            else next(
                (o for o in gc.get_objects() if isinstance(o, types.CodeType) and o.co_name == corpse_name),
                cast(types.CodeType, None),
            )
        )
        if Ψ is None:
            raise SystemError(f"Soul '{corpse_name}' purged from CPython heap.")
        Ξ: Annotated[tuple[types.CellType, ...], "Forged PyCellObject closure tuple"] = tuple(
            cast(tuple[types.CellType, ...], (lambda v=cls.__soul_cipher__(i): lambda: v)().__closure__)[0]
            for i in range(len(Ψ.co_freevars))
        )
        Λ: Annotated[types.FunctionType, "Reconstructed PyFunctionObject"] = types.FunctionType(
            Ψ, Φ.f_globals, corpse_name, None, Ξ or None
        )
        setattr(cls, corpse_name, Λ)
        Φ.f_locals[corpse_name] = Λ
        _ = (
            ctypes.pythonapi.PyFrame_LocalsToFast(ctypes.py_object(Φ), ctypes.c_int(1))
            if force_resurrect
            else None
        )
        return Λ

    @staticmethod
    def dark_ritual(
        x: Annotated[int, "64-bit integer operand"],
    ) -> Annotated[int, "Obfuscated XOR output"]:
        return (x * 0x1337) ^ 0xCAFEBABE


if __name__ == "__main__":
    _out_0: Annotated[int, "Pre-lobotomy result"] = Necromancer.dark_ritual(42)
    print(f"Living:      {hex(_out_0)}")

    addr: Annotated[VirtAddr, "Leaked PyFunctionObject ptr"]
    refs: Annotated[RefCountInt, "Live PyObject refcnt"]
    addr, _, refs = Necromancer._sever_soul(Necromancer.dark_ritual)
    print(f"Severed:     {hex(addr)} (refcnt={refs}) -> {Necromancer.dark_ritual(42)}")

    delattr(Necromancer, "dark_ritual")
    print(f"Deleted:     {'dark_ritual' not in dir(Necromancer)}")

    reborn: Annotated[Callable[[int], int], "Resurrected callable"] = Necromancer.Reload("dark_ritual")
    print(f"Resurrected: {hex(Necromancer.dark_ritual(42))}")
    print(f"Frame-bound: {hex(dark_ritual(42))}")
