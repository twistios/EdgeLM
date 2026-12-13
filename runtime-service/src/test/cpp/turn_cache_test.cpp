#include "../../main/cpp/turn_cache.h"

#include <cassert>

int main() {
    int n_past = 17;
    int decoded_token = -1;
    int decoded_position = -1;
    const bool committed = edgelm::detail::commit_cache_token(
        42, n_past, [&](int token, int position) {
            decoded_token = token;
            decoded_position = position;
            return 0;
        });
    assert(committed);
    assert(decoded_token == 42);
    assert(decoded_position == 17);
    assert(n_past == 18);

    n_past = 17;
    const bool failed = edgelm::detail::commit_cache_token(
        42, n_past, [](int, int) { return -1; });
    assert(!failed);
    assert(n_past == 17);
}