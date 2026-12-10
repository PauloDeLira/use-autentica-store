import { useState, type FormEvent } from "react";
import { fetchSizes } from "../../api/sizes";
import { fetchColors } from "../../api/colors";
import { createSize, deleteSize, setSizeActive, updateSize } from "../../api/admin/sizes";
import { createColor, deleteColor, setColorActive, updateColor } from "../../api/admin/colors";
import { useAsync } from "../../hooks/useAsync";
import { ApiError } from "../../api/client";
import { LoadingIndicator } from "../../components/common/LoadingIndicator";
import { ErrorMessage } from "../../components/common/ErrorMessage";
import { SuccessMessage } from "../../components/common/SuccessMessage";
import type { Size } from "../../types/size";
import type { Color } from "../../types/color";
import styles from "./SizesAndColors.module.css";

export function SizesAndColors() {
  return (
    <div>
      <div className={styles.header}>
        <span className={styles.eyebrow}>Organização do catálogo</span>
        <h1 className={styles.title}>Tamanhos e cores</h1>
        <p className={styles.lead}>
          Valem para a loja inteira: o que você cadastrar aqui fica disponível em todos os produtos.
        </p>
      </div>

      <SizesPanel />
      <ColorsPanel />
    </div>
  );
}

function SizesPanel() {
  const [reloadKey, setReloadKey] = useState(0);
  const sizes = useAsync(() => fetchSizes(), [reloadKey]);

  const [editing, setEditing] = useState<Size | null>(null);
  const [name, setName] = useState("");
  const [displayOrder, setDisplayOrder] = useState("0");
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  function startCreate() {
    setEditing(null);
    setName("");
    setDisplayOrder("0");
    setError(null);
  }

  function startEdit(size: Size) {
    setEditing(size);
    setName(size.name);
    setDisplayOrder(String(size.displayOrder));
    setError(null);
    setSuccess(null);
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setError(null);
    try {
      const payload = { name, displayOrder: Number(displayOrder) || 0 };
      if (editing) {
        await updateSize(editing.id, payload);
        setSuccess("Tamanho atualizado.");
      } else {
        await createSize(payload);
        setSuccess("Tamanho criado.");
      }
      startCreate();
      setReloadKey((key) => key + 1);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Não foi possível salvar o tamanho.");
    } finally {
      setSaving(false);
    }
  }

  async function handleToggleActive(size: Size) {
    setError(null);
    setSuccess(null);
    try {
      await setSizeActive(size.id, !size.active);
      setReloadKey((key) => key + 1);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Não foi possível alterar o tamanho.");
    }
  }

  async function handleDelete(size: Size) {
    if (!window.confirm(`Excluir o tamanho "${size.name}"? Essa ação não pode ser desfeita.`)) return;
    setError(null);
    setSuccess(null);
    try {
      await deleteSize(size.id);
      if (editing?.id === size.id) startCreate();
      setReloadKey((key) => key + 1);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Não foi possível excluir o tamanho.");
    }
  }

  return (
    <section className={styles.section}>
      <h2 className={styles.sectionTitle}>Tamanhos</h2>

      <div className={styles.layout}>
        <div>
          {sizes.loading && <LoadingIndicator />}
          {sizes.error && <ErrorMessage />}
          {sizes.data && (
            <div className={styles.panel}>
              {sizes.data.length === 0 ? (
                <p className={styles.empty}>Nenhum tamanho cadastrado ainda.</p>
              ) : (
                <table className={styles.table}>
                  <thead>
                    <tr>
                      <th>Nome</th>
                      <th>Ordem</th>
                      <th>Status</th>
                      <th>Ações</th>
                    </tr>
                  </thead>
                  <tbody>
                    {sizes.data.map((size) => (
                      <tr key={size.id}>
                        <td className={styles.itemName} data-label="Nome">
                          {size.name}
                        </td>
                        <td data-label="Ordem">{size.displayOrder}</td>
                        <td data-label="Status">
                          <span className={`${styles.badge} ${size.active ? "" : styles.badgeInactive}`}>
                            {size.active ? "Ativo" : "Inativo"}
                          </span>
                        </td>
                        <td data-label="Ações">
                          <div className={styles.actions}>
                            <button type="button" className={styles.linkButton} onClick={() => startEdit(size)}>
                              Editar
                            </button>
                            <button
                              type="button"
                              className={styles.linkButton}
                              onClick={() => handleToggleActive(size)}
                            >
                              {size.active ? "Desativar" : "Ativar"}
                            </button>
                            <button
                              type="button"
                              className={`${styles.linkButton} ${styles.linkButtonDanger}`}
                              onClick={() => handleDelete(size)}
                            >
                              Excluir
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          )}
        </div>

        <form className={styles.form} onSubmit={handleSubmit}>
          <h3 className={styles.formTitle}>{editing ? "Editar tamanho" : "Novo tamanho"}</h3>

          <label className={styles.field}>
            Nome
            <input
              value={name}
              onChange={(event) => setName(event.target.value)}
              placeholder="Ex: M"
              required
              maxLength={20}
            />
          </label>

          <label className={styles.field}>
            Ordem de exibição
            <input
              type="number"
              min={0}
              value={displayOrder}
              onChange={(event) => setDisplayOrder(event.target.value)}
            />
          </label>

          <div className={styles.formActions}>
            <button type="submit" className={styles.submit} disabled={saving}>
              {saving ? "Salvando..." : editing ? "Salvar alterações" : "Criar tamanho"}
            </button>
            {editing && (
              <button type="button" className={styles.cancel} onClick={startCreate}>
                Cancelar
              </button>
            )}
          </div>

          {error && <ErrorMessage message={error} />}
          {success && <SuccessMessage message={success} />}
        </form>
      </div>
    </section>
  );
}

function ColorsPanel() {
  const [reloadKey, setReloadKey] = useState(0);
  const colors = useAsync(() => fetchColors(), [reloadKey]);

  const [editing, setEditing] = useState<Color | null>(null);
  const [name, setName] = useState("");
  const [hexCode, setHexCode] = useState("#8a5d16");
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  function startCreate() {
    setEditing(null);
    setName("");
    setHexCode("#8a5d16");
    setError(null);
  }

  function startEdit(color: Color) {
    setEditing(color);
    setName(color.name);
    setHexCode(color.hexCode);
    setError(null);
    setSuccess(null);
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setError(null);
    try {
      const payload = { name, hexCode };
      if (editing) {
        await updateColor(editing.id, payload);
        setSuccess("Cor atualizada.");
      } else {
        await createColor(payload);
        setSuccess("Cor criada.");
      }
      startCreate();
      setReloadKey((key) => key + 1);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Não foi possível salvar a cor.");
    } finally {
      setSaving(false);
    }
  }

  async function handleToggleActive(color: Color) {
    setError(null);
    setSuccess(null);
    try {
      await setColorActive(color.id, !color.active);
      setReloadKey((key) => key + 1);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Não foi possível alterar a cor.");
    }
  }

  async function handleDelete(color: Color) {
    if (!window.confirm(`Excluir a cor "${color.name}"? Essa ação não pode ser desfeita.`)) return;
    setError(null);
    setSuccess(null);
    try {
      await deleteColor(color.id);
      if (editing?.id === color.id) startCreate();
      setReloadKey((key) => key + 1);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Não foi possível excluir a cor.");
    }
  }

  return (
    <section className={styles.section}>
      <h2 className={styles.sectionTitle}>Cores</h2>

      <div className={styles.layout}>
        <div>
          {colors.loading && <LoadingIndicator />}
          {colors.error && <ErrorMessage />}
          {colors.data && (
            <div className={styles.panel}>
              {colors.data.length === 0 ? (
                <p className={styles.empty}>Nenhuma cor cadastrada ainda.</p>
              ) : (
                <table className={styles.table}>
                  <thead>
                    <tr>
                      <th>Nome</th>
                      <th>Status</th>
                      <th>Ações</th>
                    </tr>
                  </thead>
                  <tbody>
                    {colors.data.map((color) => (
                      <tr key={color.id}>
                        <td className={styles.itemName} data-label="Nome">
                          <span className={styles.swatch} style={{ backgroundColor: color.hexCode }} />
                          {color.name}
                        </td>
                        <td data-label="Status">
                          <span className={`${styles.badge} ${color.active ? "" : styles.badgeInactive}`}>
                            {color.active ? "Ativa" : "Inativa"}
                          </span>
                        </td>
                        <td data-label="Ações">
                          <div className={styles.actions}>
                            <button type="button" className={styles.linkButton} onClick={() => startEdit(color)}>
                              Editar
                            </button>
                            <button
                              type="button"
                              className={styles.linkButton}
                              onClick={() => handleToggleActive(color)}
                            >
                              {color.active ? "Desativar" : "Ativar"}
                            </button>
                            <button
                              type="button"
                              className={`${styles.linkButton} ${styles.linkButtonDanger}`}
                              onClick={() => handleDelete(color)}
                            >
                              Excluir
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          )}
        </div>

        <form className={styles.form} onSubmit={handleSubmit}>
          <h3 className={styles.formTitle}>{editing ? "Editar cor" : "Nova cor"}</h3>

          <label className={styles.field}>
            Nome
            <input
              value={name}
              onChange={(event) => setName(event.target.value)}
              placeholder="Ex: Preto"
              required
              maxLength={50}
            />
          </label>

          <label className={styles.field}>
            Tom
            <input
              type="color"
              value={hexCode}
              onChange={(event) => setHexCode(event.target.value)}
              className={styles.colorPicker}
            />
          </label>

          <div className={styles.formActions}>
            <button type="submit" className={styles.submit} disabled={saving}>
              {saving ? "Salvando..." : editing ? "Salvar alterações" : "Criar cor"}
            </button>
            {editing && (
              <button type="button" className={styles.cancel} onClick={startCreate}>
                Cancelar
              </button>
            )}
          </div>

          {error && <ErrorMessage message={error} />}
          {success && <SuccessMessage message={success} />}
        </form>
      </div>
    </section>
  );
}
