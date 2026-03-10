document.addEventListener('DOMContentLoaded', function () {
    const roleSelect = document.getElementById('role');
    const areaSelect = document.getElementById('areaId');
    const gestorSelect = document.getElementById('gestorVinculadoId');
    const departamentoSelect = document.getElementById('departamentoId');

    const areaGroup = document.querySelector('.role-area-group');
    const gestorGroup = document.querySelector('.role-gestor-group');
    const departamentoGroup = document.querySelector('.role-departamento-group');

    const senhaInput = document.getElementById('senha');
    const toggleSenhaBtn = document.getElementById('toggleSenhaAdmin');

    if (toggleSenhaBtn && senhaInput) {
        toggleSenhaBtn.addEventListener('click', function () {
            const icon = toggleSenhaBtn.querySelector('i');
            const isPassword = senhaInput.type === 'password';

            senhaInput.type = isPassword ? 'text' : 'password';

            if (icon) {
                icon.classList.toggle('bi-eye', !isPassword);
                icon.classList.toggle('bi-eye-slash', isPassword);
            }
        });
    }

    async function carregarDepartamentos(areaId, departamentoSelecionado = '') {
        if (!departamentoSelect) {
            return;
        }

        if (!areaId) {
            departamentoSelect.innerHTML = '<option value="">Selecione uma área primeiro</option>';
            departamentoSelect.disabled = false;
            return;
        }

        departamentoSelect.innerHTML = '<option value="">Carregando departamentos...</option>';
        departamentoSelect.disabled = true;

        try {
            const response = await fetch(`/api/departamentos?areaId=${areaId}`, {
                headers: {
                    'X-Requested-With': 'XMLHttpRequest'
                }
            });

            if (!response.ok) {
                throw new Error('Erro ao buscar departamentos');
            }

            const departamentos = await response.json();

            departamentoSelect.innerHTML = '<option value="">Selecione</option>';

            departamentos.forEach(departamento => {
                const option = document.createElement('option');
                option.value = departamento.id;
                option.textContent = departamento.nome;

                if (String(departamento.id) === String(departamentoSelecionado)) {
                    option.selected = true;
                }

                departamentoSelect.appendChild(option);
            });

            departamentoSelect.disabled = false;
        } catch (error) {
            console.error(error);
            departamentoSelect.innerHTML = '<option value="">Erro ao carregar departamentos</option>';
            departamentoSelect.disabled = true;
        }
    }

    function atualizarCamposPorRole() {
        if (!roleSelect) {
            return;
        }

        const role = roleSelect.value;

        if (areaGroup) areaGroup.style.display = 'none';
        if (gestorGroup) gestorGroup.style.display = 'none';
        if (departamentoGroup) departamentoGroup.style.display = 'none';

        if (areaSelect) areaSelect.required = false;
        if (gestorSelect) gestorSelect.required = false;

        if (role === 'GESTOR') {
            if (areaGroup) areaGroup.style.display = 'block';
            if (departamentoGroup) departamentoGroup.style.display = 'block';

            if (areaSelect) areaSelect.required = true;
            if (gestorSelect) {
                gestorSelect.required = false;
                gestorSelect.value = '';
            }
        } else if (role === 'FUNCIONARIO') {
            if (gestorGroup) gestorGroup.style.display = 'block';

            if (gestorSelect) gestorSelect.required = true;

            if (areaSelect) {
                areaSelect.required = false;
                areaSelect.value = '';
            }

            if (departamentoSelect) {
                departamentoSelect.innerHTML = '<option value="">Não se aplica para funcionário</option>';
                departamentoSelect.disabled = true;
            }
        } else {
            if (areaSelect) {
                areaSelect.value = '';
                areaSelect.required = false;
            }

            if (gestorSelect) {
                gestorSelect.value = '';
                gestorSelect.required = false;
            }

            if (departamentoSelect) {
                departamentoSelect.innerHTML = '<option value="">Não se aplica</option>';
                departamentoSelect.disabled = true;
            }
        }

        if (role === 'GESTOR' && areaSelect && departamentoSelect) {
            departamentoSelect.disabled = false;
            const departamentoSelecionado = departamentoSelect.dataset.selected || '';
            if (areaSelect.value) {
                carregarDepartamentos(areaSelect.value, departamentoSelecionado);
            } else {
                departamentoSelect.innerHTML = '<option value="">Selecione uma área primeiro</option>';
            }
        }
    }

    if (roleSelect) {
        roleSelect.addEventListener('change', atualizarCamposPorRole);
        atualizarCamposPorRole();
    }

    if (areaSelect && departamentoSelect) {
        areaSelect.addEventListener('change', function () {
            if (roleSelect && roleSelect.value === 'GESTOR') {
                carregarDepartamentos(this.value);
            }
        });
    }
});