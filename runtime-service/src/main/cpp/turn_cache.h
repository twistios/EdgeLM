#pragma once

namespace edgelm {
namespace detail {

template <typename Decode>
bool commit_cache_token(int token, int& n_past, Decode decode) {
    const int position = n_past;
    if (decode(token, position) != 0) return false;
    ++n_past;
    return true;
}

} // namespace detail
} // namespace edgelm