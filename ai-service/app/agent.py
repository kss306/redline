from laya import Router

_router: Router | None = None


def get_router() -> Router:
    global _router
    if _router is None:
        _router = Router()
    return _router


def is_loaded() -> bool:
    return _router is not None
