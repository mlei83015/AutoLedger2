export MAMBA_ROOT_PREFIX="/opt/conda"
__mamba_setup="$("/opt/conda/bin/mamba" shell hook --shell posix 2> /dev/null)"
if [ $? -eq 0 ]; then
    eval "$__mamba_setup"
else
    alias mamba="/opt/conda/bin/mamba"  # Fallback on help from mamba activate
fi
unset __mamba_setup
